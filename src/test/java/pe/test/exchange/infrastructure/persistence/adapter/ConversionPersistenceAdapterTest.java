
package pe.test.exchange.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
//import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.infrastructure.persistence.entity.ConversionJpaEntity;
import pe.test.exchange.infrastructure.persistence.repository.SpringDataConversionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(ConversionPersistenceAdapter.class)
class ConversionPersistenceAdapterTest {

    @Autowired
    private ConversionPersistenceAdapter adapter;

    @Autowired
    private SpringDataConversionRepository jpaRepository;

    private Conversion createConversion() {
        return new Conversion(
                new BigDecimal("100.00"),
                new CurrencyCode("USD"),
                new CurrencyCode("PEN"),
                new BigDecimal("3.4701"),
                new BigDecimal("347.01"),
                LocalDateTime.of(2026, 12, 22, 10, 30)
        );
    }

    @Test
    void shouldSaveConversionSuccessfully() {
        Conversion conversion = createConversion();

        Conversion saved = adapter.save(conversion);

        assertThat(saved).isNotNull();
        assertThat(saved.monto()).isEqualByComparingTo("100.00");
        assertThat(saved.montoConvertido()).isEqualByComparingTo("347.01");
    }

    @Test
    void shouldPersistConversionInDatabase() {
        adapter.save(createConversion());

        List<ConversionJpaEntity> conversions =
                jpaRepository.findAll();

        assertThat(conversions).hasSize(1);
    }

    @Test
    void shouldGenerateDatabaseIdWhenSaving() {
        adapter.save(createConversion());

        ConversionJpaEntity entity =
                jpaRepository.findAll().get(0);

        assertThat(entity.getId()).isNotNull();
        assertThat(entity.getId()).isPositive();
    }

    @Test
    void shouldPersistOriginalAmountCorrectly() {
        adapter.save(createConversion());

        ConversionJpaEntity entity =
                jpaRepository.findAll().get(0);

        assertThat(entity.getMonto())
                .isEqualByComparingTo("100.00");
    }

    @Test
    void shouldPersistOriginAndDestinationCurrencies() {
        adapter.save(createConversion());

        ConversionJpaEntity entity =
                jpaRepository.findAll().get(0);

        assertThat(entity.getMonedaOrigen()).isEqualTo("USD");
        assertThat(entity.getMonedaDestino()).isEqualTo("PEN");
    }

    @Test
    void shouldPersistExchangeRateAndConvertedAmount() {
        adapter.save(createConversion());

        ConversionJpaEntity entity =
                jpaRepository.findAll().get(0);

        assertThat(entity.getTipoCambio())
                .isEqualByComparingTo("3.4701");

        assertThat(entity.getMontoConvertido())
                .isEqualByComparingTo("347.01");
    }

    @Test
    void shouldPersistOperationDateCorrectly() {
        Conversion conversion = createConversion();

        adapter.save(conversion);

        ConversionJpaEntity entity =
                jpaRepository.findAll().get(0);

        assertThat(entity.getFechaOperacion())
                .isEqualTo(conversion.fechaOperacion());
    }

    @Test
    void shouldSaveMultipleConversionsWithoutOverwriting() {
        Conversion first = createConversion();

        Conversion second = new Conversion(
                new BigDecimal("200.00"),
                new CurrencyCode("USD"),
                new CurrencyCode("PEN"),
                new BigDecimal("3.4701"),
                new BigDecimal("694.02"),
                LocalDateTime.of(2026, 12, 22, 11, 30)
        );

        adapter.save(first);
        adapter.save(second);

        assertThat(jpaRepository.count()).isEqualTo(2);
    }
}
