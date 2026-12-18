
package pe.test.exchange.infrastructure.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pe.test.exchange.application.port.out.ExchangeRateProvider;
import pe.test.exchange.domain.exception.ExchangeRateNotFoundException;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.model.ExchangeRate;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class ExchangeRateApiAdapter implements ExchangeRateProvider {

    private final ExchangeRateApiClient exchangeRateApiClient;
    private final String apiKey;

    public ExchangeRateApiAdapter(
            ExchangeRateApiClient exchangeRateApiClient,
            @Value("${exchange-rate.api.key}") String apiKey
    ) {
        this.exchangeRateApiClient = exchangeRateApiClient;
        this.apiKey = apiKey;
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

        ExchangeRateApiResponse response =
                exchangeRateApiClient.getLatestRates(
                        apiKey,
                        monedaOrigen.value()
                );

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
