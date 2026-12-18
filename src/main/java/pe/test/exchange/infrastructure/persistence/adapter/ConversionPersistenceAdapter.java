
package pe.test.exchange.infrastructure.persistence.adapter;

import org.springframework.stereotype.Repository;
import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.repository.ConversionRepository;
import pe.test.exchange.infrastructure.persistence.entity.ConversionJpaEntity;
import pe.test.exchange.infrastructure.persistence.repository.SpringDataConversionRepository;

@Repository
public class ConversionPersistenceAdapter implements ConversionRepository {

    private final SpringDataConversionRepository jpaRepository;

    public ConversionPersistenceAdapter(
            SpringDataConversionRepository jpaRepository
    ) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Conversion save(Conversion conversion) {

        ConversionJpaEntity entity = new ConversionJpaEntity(
                conversion.monto(),
                conversion.monedaOrigen().value(),
                conversion.monedaDestino().value(),
                conversion.tipoCambio(),
                conversion.montoConvertido(),
                conversion.fechaOperacion()
        );

        ConversionJpaEntity savedEntity = jpaRepository.save(entity);

        return new Conversion(
                savedEntity.getMonto(),
                new CurrencyCode(savedEntity.getMonedaOrigen()),
                new CurrencyCode(savedEntity.getMonedaDestino()),
                savedEntity.getTipoCambio(),
                savedEntity.getMontoConvertido(),
                savedEntity.getFechaOperacion()
        );
    }
}
