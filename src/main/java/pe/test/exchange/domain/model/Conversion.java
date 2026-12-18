
package pe.test.exchange.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record Conversion(
    BigDecimal monto,
    CurrencyCode monedaOrigen,
    CurrencyCode monedaDestino,
    BigDecimal tipoCambio,
    BigDecimal montoConvertido,
    LocalDateTime fechaOperacion
) {

    public Conversion {
        Objects.requireNonNull(monto);
        Objects.requireNonNull(monedaOrigen);
        Objects.requireNonNull(monedaDestino);
        Objects.requireNonNull(tipoCambio);
        Objects.requireNonNull(montoConvertido);
        Objects.requireNonNull(fechaOperacion);

        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Amount must be greater than zero"
            );
        }

        if (tipoCambio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Exchange rate must be positive"
            );
        }
    }
}
