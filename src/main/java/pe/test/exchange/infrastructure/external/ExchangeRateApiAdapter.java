package pe.test.exchange.infrastructure.external;

import feign.FeignException;
import io.github.resilience4j.retry.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
//import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;
import pe.test.exchange.application.port.out.ExchangeRateProvider;
import pe.test.exchange.domain.exception.ExchangeRateNotFoundException;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.model.ExchangeRate;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

import java.math.BigDecimal;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class ExchangeRateApiAdapter implements ExchangeRateProvider {

    private final ExchangeRateApiClient exchangeRateApiClient;
    private final String apiKey;
    private final Retry retry;
    private final CircuitBreaker circuitBreaker;

    public ExchangeRateApiAdapter(
            ExchangeRateApiClient exchangeRateApiClient,
            @Value("${exchange-rate.api.key}") String apiKey,
            Retry retry,
            CircuitBreakerFactory<?, ?> circuitBreakerFactory
    ) {
        this.exchangeRateApiClient = exchangeRateApiClient;
        this.apiKey = apiKey;
        this.retry = retry;
        this.circuitBreaker =
                circuitBreakerFactory.create("exchangeRateApi");
    }

    @Override
    public ExchangeRate getExchangeRate(
            CurrencyCode monedaOrigen,
            CurrencyCode monedaDestino
    ) {

        if (monedaOrigen.equals(monedaDestino)) {
            return new ExchangeRate(
                    monedaOrigen,
                    monedaDestino,
                    BigDecimal.ONE
            );
        }

        Supplier<ExchangeRateApiResponse> protectedCall = () ->
                circuitBreaker.run(
                        () -> exchangeRateApiClient.getLatestRates(
                                apiKey,
                                monedaOrigen.value()
                        ),
                        throwable -> {
                            if (throwable instanceof RuntimeException runtimeException) {
                                throw runtimeException;
                            }

                            throw new IllegalStateException(
                                    "Error al consultar el proveedor de tipo de cambio",
                                    throwable
                            );
                        }
                );

        ExchangeRateApiResponse response =
                Retry.decorateSupplier(retry, protectedCall).get();

        if (response == null
                || !"success".equalsIgnoreCase(response.result())
                || response.conversionRates() == null) {
            throw new ExchangeRateNotFoundException(
                    "No fue posible obtener el tipo de cambio"
            );
        }

        Map<String, BigDecimal> rates = response.conversionRates();

        BigDecimal rate = rates.get(monedaDestino.value());

        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ExchangeRateNotFoundException(
                    "No existe tipo de cambio para "
                            + monedaOrigen.value()
                            + " a "
                            + monedaDestino.value()
            );
        }

        return new ExchangeRate(
                monedaOrigen,
                monedaDestino,
                rate
        );
    }
}