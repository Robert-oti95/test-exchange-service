
package pe.test.exchange.infrastructure.external;

import feign.FeignException;
import feign.RetryableException;
import feign.Request;
import feign.Response;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.test.exchange.domain.exception.ExchangeRateNotFoundException;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.model.ExchangeRate;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRateApiAdapterTest {

    @Mock
    private ExchangeRateApiClient exchangeRateApiClient;

    @Mock
    private CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    @Mock
    private CircuitBreaker circuitBreaker;

    private ExchangeRateApiAdapter adapter;

    private Retry retry;

    private CurrencyCode monedaOrigen;
    private CurrencyCode monedaDestino;

    private static final String API_KEY = "test-api-key";

    @BeforeEach
    void setUp() {

        RetryConfig retryConfig = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ZERO)
                .retryOnException(exception ->
                        exception instanceof RetryableException
                        || (exception instanceof FeignException feignException
                            && (feignException.status() == 429
                                || feignException.status() >= 500))
                )
                .build();

        retry = Retry.of("exchangeRateApi", retryConfig);

        when(circuitBreakerFactory.create("exchangeRateApi"))
                .thenReturn(circuitBreaker);

        // Simula el comportamiento normal del Circuit Breaker.
        // Ejecuta la operación y utiliza el fallback si ocurre un error.
        lenient().doAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(0);

            try {
                return supplier.get();
            } catch (Throwable throwable) {
                Function<Throwable, ?> fallback =
                        invocation.getArgument(1);

                return fallback.apply(throwable);
            }
        }).when(circuitBreaker).run(
                any(Supplier.class),
                any(Function.class)
        );

        adapter = new ExchangeRateApiAdapter(
                exchangeRateApiClient,
                API_KEY,
                retry,
                circuitBreakerFactory
        );

        monedaOrigen = new CurrencyCode("USD");
        monedaDestino = new CurrencyCode("PEN");
    }

    @Test
    void shouldReturnExchangeRateSuccessfully() {

        ExchangeRateApiResponse apiResponse =
                new ExchangeRateApiResponse(
                        "success",
                        "USD",
                        Map.of(
                                "PEN", new BigDecimal("3.5000"),
                                "EUR", new BigDecimal("0.8500")
                        )
                );

        when(exchangeRateApiClient.getLatestRates(
                API_KEY,
                "USD"
        )).thenReturn(apiResponse);

        ExchangeRate result = adapter.getExchangeRate(
                monedaOrigen,
                monedaDestino
        );

        assertNotNull(result);
        assertEquals(monedaOrigen, result.monedaOrigen());
        assertEquals(monedaDestino, result.monedaDestino());

        assertEquals(
                0,
                new BigDecimal("3.5000").compareTo(result.rate())
        );

        verify(exchangeRateApiClient)
                .getLatestRates(API_KEY, "USD");

        verify(circuitBreaker).run(
                any(Supplier.class),
                any(Function.class)
        );
    }

    @Test
    void shouldReturnOneWhenCurrenciesAreEqual() {

        ExchangeRate result = adapter.getExchangeRate(
                monedaOrigen,
                monedaOrigen
        );

        assertNotNull(result);

        assertEquals(
                0,
                BigDecimal.ONE.compareTo(result.rate())
        );

        assertEquals(monedaOrigen, result.monedaOrigen());
        assertEquals(monedaOrigen, result.monedaDestino());

        verifyNoInteractions(exchangeRateApiClient);
        verifyNoInteractions(circuitBreaker);
    }

    @Test
    void shouldThrowExceptionWhenApiResponseIsNull() {

        when(exchangeRateApiClient.getLatestRates(
                API_KEY,
                "USD"
        )).thenReturn(null);

        assertThrows(
                ExchangeRateNotFoundException.class,
                () -> adapter.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenApiResultIsNotSuccess() {

        ExchangeRateApiResponse apiResponse =
                new ExchangeRateApiResponse(
                        "error",
                        "USD",
                        Map.of("PEN", new BigDecimal("3.5000"))
                );

        when(exchangeRateApiClient.getLatestRates(
                API_KEY,
                "USD"
        )).thenReturn(apiResponse);

        assertThrows(
                ExchangeRateNotFoundException.class,
                () -> adapter.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenConversionRatesAreNull() {

        ExchangeRateApiResponse apiResponse =
                new ExchangeRateApiResponse(
                        "success",
                        "USD",
                        null
                );

        when(exchangeRateApiClient.getLatestRates(
                API_KEY,
                "USD"
        )).thenReturn(apiResponse);

        assertThrows(
                ExchangeRateNotFoundException.class,
                () -> adapter.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenDestinationCurrencyDoesNotExist() {

        ExchangeRateApiResponse apiResponse =
                new ExchangeRateApiResponse(
                        "success",
                        "USD",
                        Map.of("EUR", new BigDecimal("0.8500"))
                );

        when(exchangeRateApiClient.getLatestRates(
                API_KEY,
                "USD"
        )).thenReturn(apiResponse);

        assertThrows(
                ExchangeRateNotFoundException.class,
                () -> adapter.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenExchangeRateIsZero() {

        ExchangeRateApiResponse apiResponse =
                new ExchangeRateApiResponse(
                        "success",
                        "USD",
                        Map.of("PEN", BigDecimal.ZERO)
                );

        when(exchangeRateApiClient.getLatestRates(
                API_KEY,
                "USD"
        )).thenReturn(apiResponse);

        assertThrows(
                ExchangeRateNotFoundException.class,
                () -> adapter.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenExchangeRateIsNegative() {

        ExchangeRateApiResponse apiResponse =
                new ExchangeRateApiResponse(
                        "success",
                        "USD",
                        Map.of("PEN", new BigDecimal("-3.5000"))
                );

        when(exchangeRateApiClient.getLatestRates(
                API_KEY,
                "USD"
        )).thenReturn(apiResponse);

        assertThrows(
                ExchangeRateNotFoundException.class,
                () -> adapter.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                )
        );
    }

    // Comprueba que Retry reintenta ante HTTP 500
    // y consigue una respuesta exitosa en el tercer intento.
    @Test
    void shouldRetryWhenApiReturns500AndThenSucceed() {

        ExchangeRateApiResponse apiResponse =
                new ExchangeRateApiResponse(
                        "success",
                        "USD",
                        Map.of("PEN", new BigDecimal("3.5000"))
                );

        FeignException serverError = createServerErrorException();

        when(exchangeRateApiClient.getLatestRates(API_KEY, "USD"))
                .thenThrow(serverError)
                .thenThrow(serverError)
                .thenReturn(apiResponse);

        ExchangeRate result = adapter.getExchangeRate(
                monedaOrigen,
                monedaDestino
        );

        assertNotNull(result);

        assertEquals(
                0,
                new BigDecimal("3.5000").compareTo(result.rate())
        );

        verify(exchangeRateApiClient, times(3))
                .getLatestRates(API_KEY, "USD");
    }

    // Comprueba que Retry se detiene después de tres intentos fallidos.
    @Test
    void shouldStopRetryingAfterThreeFailedAttempts() {

        FeignException serverError = createServerErrorException();

        when(exchangeRateApiClient.getLatestRates(API_KEY, "USD"))
                .thenThrow(serverError);

        assertThrows(
                FeignException.class,
                () -> adapter.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                )
        );

        verify(exchangeRateApiClient, times(3))
                .getLatestRates(API_KEY, "USD");
    }

    // Construye una excepción Feign simulando una respuesta HTTP 500.
    private FeignException createServerErrorException() {

        Request request = Request.create(
                Request.HttpMethod.GET,
                "/latest/USD",
                Map.of(),
                (byte[]) null,
                StandardCharsets.UTF_8,
                null
        );

        Response response = Response.builder()
                .status(500)
                .reason("Internal Server Error")
                .request(request)
                .headers(Map.of())
                .build();

        return FeignException.errorStatus(
                "getLatestRates",
                response
        );
    }
}
