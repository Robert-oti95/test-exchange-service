
package pe.test.exchange.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record ExchangeRate(
    CurrencyCode monedaOrigen,
    CurrencyCode monedaDestino,
    BigDecimal rate
) {

    public ExchangeRate {
        Objects.requireNonNull(monedaOrigen);
        Objects.requireNonNull(monedaDestino);
        Objects.requireNonNull(rate);

        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Exchange rate must be greater than zero"
            );
        }
    }
}
