
package pe.test.exchange.application.service;

import org.springframework.stereotype.Service;
import pe.test.exchange.application.dto.ConversionRequest;
import pe.test.exchange.application.dto.ConversionResponse;
import pe.test.exchange.application.mapper.ConversionMapper;
import pe.test.exchange.application.port.out.ExchangeRateProvider;
import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.model.ExchangeRate;
import pe.test.exchange.domain.repository.ConversionRepository;
import pe.test.exchange.domain.service.ConversionDomainService;

@Service
public class ConversionApplicationService {

    private final ExchangeRateProvider exchangeRateProvider;
    private final ConversionDomainService conversionDomainService;
    private final ConversionRepository conversionRepository;
    private final ConversionMapper conversionMapper;

    public ConversionApplicationService(
            ExchangeRateProvider exchangeRateProvider,
            ConversionDomainService conversionDomainService,
            ConversionRepository conversionRepository,
            ConversionMapper conversionMapper
    ) {
        this.exchangeRateProvider = exchangeRateProvider;
        this.conversionDomainService = conversionDomainService;
        this.conversionRepository = conversionRepository;
        this.conversionMapper = conversionMapper;
    }

    public ConversionResponse convert(ConversionRequest request) {

        CurrencyCode monedaOrigen =
                new CurrencyCode(request.monedaOrigen());

        CurrencyCode monedaDestino =
                new CurrencyCode(request.monedaDestino());

        ExchangeRate exchangeRate =
                exchangeRateProvider.getExchangeRate(
                        monedaOrigen,
                        monedaDestino
                );

        Conversion conversion =
                conversionDomainService.convert(
                        request.monto(),
                        monedaOrigen,
                        monedaDestino,
                        exchangeRate
                );

        Conversion conversionGuardada =
                conversionRepository.save(conversion);

        return conversionMapper.toResponse(conversionGuardada);
    }
}