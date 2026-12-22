
package pe.test.exchange.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExchangeRateTest {

    private final CurrencyCode usd = new CurrencyCode("USD");
    private final CurrencyCode pen = new CurrencyCode("PEN");

    @Test
    void shouldCreateExchangeRateSuccessfully() {
        ExchangeRate rate = new ExchangeRate(
                usd,
                pen,
                new BigDecimal("3.4701")
        );

        assertThat(rate.monedaOrigen()).isEqualTo(usd);
        assertThat(rate.monedaDestino()).isEqualTo(pen);
        assertThat(rate.rate()).isEqualByComparingTo("3.4701");
    }

    @Test
    void shouldAcceptRateEqualToOne() {
        ExchangeRate rate = new ExchangeRate(
                usd,
                usd,
                BigDecimal.ONE
        );

        assertThat(rate.rate()).isEqualByComparingTo("1");
    }

    @Test
    void shouldRejectNullOriginCurrency() {
        assertThatThrownBy(() ->
                new ExchangeRate(null, pen, new BigDecimal("3.47")))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullDestinationCurrency() {
        assertThatThrownBy(() ->
                new ExchangeRate(usd, null, new BigDecimal("3.47")))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullRate() {
        assertThatThrownBy(() ->
                new ExchangeRate(usd, pen, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectZeroRate() {
        assertThatThrownBy(() ->
                new ExchangeRate(usd, pen, BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Exchange rate must be greater than zero");
    }

    @Test
    void shouldRejectNegativeRate() {
        assertThatThrownBy(() ->
                new ExchangeRate(usd, pen, new BigDecimal("-1.5")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
