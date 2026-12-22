
package pe.test.exchange.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import pe.test.exchange.domain.exception.InvalidAmountException;
import pe.test.exchange.domain.exception.InvalidCurrencyException;
import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.model.ExchangeRate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConversionDomainServiceTest {

    private ConversionDomainService service;

    private CurrencyCode usd;
    private CurrencyCode pen;

    @BeforeEach
    void setUp() {
        service = new ConversionDomainService();
        usd = new CurrencyCode("USD");
        pen = new CurrencyCode("PEN");
    }

    @Test
    void shouldConvertAmountSuccessfully() {
        BigDecimal monto = new BigDecimal("100.00");

        ExchangeRate rate = new ExchangeRate(
                usd,
                pen,
                new BigDecimal("3.4701")
        );

        Conversion result = service.convert(monto, usd, pen, rate);

        assertThat(result.monto()).isEqualByComparingTo("100.00");
        assertThat(result.montoConvertido()).isEqualByComparingTo("347.01");
        assertThat(result.tipoCambio()).isEqualByComparingTo("3.4701");
        assertThat(result.monedaOrigen()).isEqualTo(usd);
        assertThat(result.monedaDestino()).isEqualTo(pen);
        assertThat(result.fechaOperacion()).isNotNull();
    }

    @Test
    void shouldRejectNullAmount() {
        ExchangeRate rate = new ExchangeRate(
                usd, pen, new BigDecimal("3.47")
        );

        assertThatThrownBy(() -> service.convert(null, usd, pen, rate))
                .isInstanceOf(InvalidAmountException.class)
                .hasMessage("El monto debe ser mayor que cero");
    }

    @Test
    void shouldRejectZeroAmount() {
        ExchangeRate rate = new ExchangeRate(
                usd, pen, new BigDecimal("3.47")
        );

        assertThatThrownBy(() ->
                service.convert(BigDecimal.ZERO, usd, pen, rate))
                .isInstanceOf(InvalidAmountException.class);
    }

    @Test
    void shouldRejectNegativeAmount() {
        ExchangeRate rate = new ExchangeRate(
                usd, pen, new BigDecimal("3.47")
        );

        assertThatThrownBy(() ->
                service.convert(new BigDecimal("-10"), usd, pen, rate))
                .isInstanceOf(InvalidAmountException.class);
    }

    @Test
    void shouldRejectMismatchedOriginCurrency() {
        CurrencyCode eur = new CurrencyCode("EUR");

        ExchangeRate rate = new ExchangeRate(
                usd, pen, new BigDecimal("3.47")
        );

        assertThatThrownBy(() ->
                service.convert(new BigDecimal("100"), eur, pen, rate))
                .isInstanceOf(InvalidCurrencyException.class)
                .hasMessage("Las monedas no coinciden con la tasa de cambio");
    }

    @Test
    void shouldRejectMismatchedDestinationCurrency() {
        CurrencyCode eur = new CurrencyCode("EUR");

        ExchangeRate rate = new ExchangeRate(
                usd, pen, new BigDecimal("3.47")
        );

        assertThatThrownBy(() ->
                service.convert(new BigDecimal("100"), usd, eur, rate))
                .isInstanceOf(InvalidCurrencyException.class)
                .hasMessage("Las monedas no coinciden con la tasa de cambio");
    }

    @Test
    void shouldRoundHalfUpWhenThirdDecimalIsFive() {
        ExchangeRate rate = new ExchangeRate(
                usd, pen, new BigDecimal("1.235")
        );

        Conversion result = service.convert(
                BigDecimal.ONE, usd, pen, rate
        );

        assertThat(result.montoConvertido()).isEqualByComparingTo("1.24");
    }

    @Test
    void shouldRoundDownWhenThirdDecimalIsLessThanFive() {
        ExchangeRate rate = new ExchangeRate(
                usd, pen, new BigDecimal("1.234")
        );

        Conversion result = service.convert(
                BigDecimal.ONE, usd, pen, rate
        );

        assertThat(result.montoConvertido()).isEqualByComparingTo("1.23");
    }

    @Test
    void shouldConvertWhenOriginAndDestinationAreTheSame() {
        ExchangeRate rate = new ExchangeRate(
                usd, usd, BigDecimal.ONE
        );

        Conversion result = service.convert(
                new BigDecimal("150.50"), usd, usd, rate
        );

        assertThat(result.montoConvertido())
                .isEqualByComparingTo("150.50");
        assertThat(result.tipoCambio()).isEqualByComparingTo("1");
    }

    @Test
    void shouldRegisterOperationDateBetweenExecutionTimes() {
        ExchangeRate rate = new ExchangeRate(
                usd, pen, new BigDecimal("3.47")
        );

        LocalDateTime before = LocalDateTime.now();

        Conversion result = service.convert(
                new BigDecimal("100"), usd, pen, rate
        );

        LocalDateTime after = LocalDateTime.now();

        assertThat(result.fechaOperacion())
                .isBetween(before, after);
    }
}
