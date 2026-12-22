
package pe.test.exchange.infrastructure.external;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.test.exchange.domain.exception.ExchangeRateNotFoundException;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.model.ExchangeRate;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRateApiAdapterTest {

    @Mock
    private ExchangeRateApiClient exchangeRateApiClient;

    private ExchangeRateApiAdapter adapter;

    private CurrencyCode monedaOrigen;
    private CurrencyCode monedaDestino;

    private static final String API_KEY = "test-api-key";

    @BeforeEach
    void setUp() {
        adapter = new ExchangeRateApiAdapter(
                exchangeRateApiClient,
                API_KEY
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
                        Map.of(
                                "EUR", new BigDecimal("0.8500")
                        )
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
                        Map.of(
                                "PEN", BigDecimal.ZERO
                        )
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
                        Map.of(
                                "PEN", new BigDecimal("-3.5000")
                        )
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
}
