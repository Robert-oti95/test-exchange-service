package pe.test.exchange.application.port.out;

import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.model.ExchangeRate;

public interface ExchangeRateProvider {

    ExchangeRate getExchangeRate(
            CurrencyCode monedaOrigen,
            CurrencyCode monedaDestino
    );
}
