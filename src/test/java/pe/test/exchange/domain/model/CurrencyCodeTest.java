
package pe.test.exchange.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CurrencyCodeTest {

    @Test
    void shouldCreateCurrencyCodeSuccessfully() {
        CurrencyCode currency = new CurrencyCode("USD");

        assertThat(currency.value()).isEqualTo("USD");
    }

    @Test
    void shouldConvertLowercaseCodeToUppercase() {
        CurrencyCode currency = new CurrencyCode("usd");

        assertThat(currency.value()).isEqualTo("USD");
    }

    @Test
    void shouldRemoveLeadingAndTrailingSpaces() {
        CurrencyCode currency = new CurrencyCode(" PEN ");

        assertThat(currency.value()).isEqualTo("PEN");
    }

    @Test
    void shouldRejectCodeWithLessThanThreeCharacters() {
        assertThatThrownBy(() -> new CurrencyCode("US"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid currency code: US");
    }

    @Test
    void shouldRejectCodeWithMoreThanThreeCharacters() {
        assertThatThrownBy(() -> new CurrencyCode("USDD"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectCodeContainingNumbers() {
        assertThatThrownBy(() -> new CurrencyCode("US1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectEmptyCode() {
        assertThatThrownBy(() -> new CurrencyCode(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullCode() {
        assertThatThrownBy(() -> new CurrencyCode(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Currency cannot be null");
    }
}
