
package pe.test.exchange.domain.service;

import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.model.ExchangeRate;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.exception.InvalidAmountException;
import pe.test.exchange.domain.exception.InvalidCurrencyException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class ConversionDomainService {

    public Conversion convert(
        BigDecimal monto,
        CurrencyCode monedaOrigen,
        CurrencyCode monedaDestino,
        ExchangeRate exchangeRate
    ) {

        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(
                "El monto debe ser mayor que cero"
            );
        }

        if (!monedaOrigen.equals(exchangeRate.monedaOrigen())
        || !monedaDestino.equals(exchangeRate.monedaDestino())) {
            throw new InvalidCurrencyException(
                "Las monedas no coinciden con la tasa de cambio"
            );
        }

        BigDecimal montoConvertido = monto
            .multiply(exchangeRate.rate())
            .setScale(2, RoundingMode.HALF_UP);

        return new Conversion(
            monto,
            monedaOrigen,
            monedaDestino,
            exchangeRate.rate(),
            montoConvertido,
            LocalDateTime.now()
        );
    }
}
