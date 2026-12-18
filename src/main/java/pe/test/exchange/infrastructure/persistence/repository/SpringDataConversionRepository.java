package pe.test.exchange.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.test.exchange.infrastructure.persistence.entity.ConversionJpaEntity;

public interface SpringDataConversionRepository
        extends JpaRepository<ConversionJpaEntity, Long> {
}
