
package pe.test.exchange.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConversionResponse(
        BigDecimal monto,
        BigDecimal montoConvertido,
        String monedaOrigen,
        String monedaDestino,
        BigDecimal tipoCambio,
        LocalDateTime fechaOperacion
) {
}
