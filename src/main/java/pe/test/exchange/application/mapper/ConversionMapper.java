
package pe.test.exchange.application.mapper;

import org.springframework.stereotype.Component;
import pe.test.exchange.application.dto.ConversionResponse;
import pe.test.exchange.domain.model.Conversion;

@Component
public class ConversionMapper {

    public ConversionResponse toResponse(Conversion conversion) {
        return new ConversionResponse(
                conversion.monto(),
                conversion.montoConvertido(),
                conversion.monedaOrigen().value(),
                conversion.monedaDestino().value(),
                conversion.tipoCambio(),
                conversion.fechaOperacion()
        );
    }
}