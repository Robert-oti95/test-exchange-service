
package pe.test.exchange.domain.model;

import java.util.Locale;
import java.util.Objects;

public record CurrencyCode(String value) {

    public CurrencyCode {
        Objects.requireNonNull(value, "Currency cannot be null");

        value = value.trim().toUpperCase(Locale.ROOT);

        if (!value.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(
                "Invalid currency code: " + value
            );
        }
    }
}
