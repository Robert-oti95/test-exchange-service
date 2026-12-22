
package pe.test.exchange.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.test.exchange.application.dto.ConversionRequest;
import pe.test.exchange.application.dto.ConversionResponse;
import pe.test.exchange.application.mapper.ConversionMapper;
import pe.test.exchange.application.port.out.ExchangeRateProvider;
import pe.test.exchange.domain.exception.ExchangeRateNotFoundException;
import pe.test.exchange.domain.model.Conversion;
import pe.test.exchange.domain.model.CurrencyCode;
import pe.test.exchange.domain.model.ExchangeRate;
import pe.test.exchange.domain.repository.ConversionRepository;
import pe.test.exchange.domain.service.ConversionDomainService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversionApplicationServiceTest {

    @Mock
    private ExchangeRateProvider exchangeRateProvider;

    @Mock
    private ConversionDomainService conversionDomainService;

    @Mock
    private ConversionRepository conversionRepository;

    @Mock
    private ConversionMapper conversionMapper;

    @InjectMocks
    private ConversionApplicationService applicationService;

    private ConversionRequest request;
    private CurrencyCode monedaOrigen;
    private CurrencyCode monedaDestino;
    private ExchangeRate exchangeRate;
    private Conversion conversion;
    private ConversionResponse response;

    @BeforeEach
    void setUp() {
        monedaOrigen = new CurrencyCode("USD");
        monedaDestino = new CurrencyCode("PEN");

        request = new ConversionRequest(
                new BigDecimal("100.00"),
                "USD",
                "PEN"
        );

        exchangeRate = new ExchangeRate(
                monedaOrigen,
                monedaDestino,
                new BigDecimal("3.5000")
        );

        conversion = new Conversion(
                new BigDecimal("100.00"),
                monedaOrigen,
                monedaDestino,
                new BigDecimal("3.5000"),
                new BigDecimal("350.00"),
                LocalDateTime.now()
        );

        response = new ConversionResponse(
                new BigDecimal("100.00"),
                new BigDecimal("350.00"),
                "USD",
                "PEN",
                new BigDecimal("3.5000"),
                conversion.fechaOperacion()
        );
    }

    @Test
    void shouldConvertSuccessfully() {
        when(exchangeRateProvider.getExchangeRate(
                monedaOrigen, monedaDestino
        )).thenReturn(exchangeRate);

        when(conversionDomainService.convert(
                request.monto(),
                monedaOrigen,
                monedaDestino,
                exchangeRate
        )).thenReturn(conversion);

        when(conversionRepository.save(conversion))
                .thenReturn(conversion);

        when(conversionMapper.toResponse(conversion))
                .thenReturn(response);

        ConversionResponse result = applicationService.convert(request);

        assertNotNull(result);
        assertEquals(response, result);

        verify(exchangeRateProvider).getExchangeRate(
                monedaOrigen, monedaDestino
        );
        verify(conversionDomainService).convert(
                request.monto(),
                monedaOrigen,
                monedaDestino,
                exchangeRate
        );
        verify(conversionRepository).save(conversion);
        verify(conversionMapper).toResponse(conversion);
    }

    @Test
    void shouldRequestExchangeRateWithCorrectCurrencies() {
        when(exchangeRateProvider.getExchangeRate(
                monedaOrigen, monedaDestino
        )).thenReturn(exchangeRate);

        when(conversionDomainService.convert(
                request.monto(),
                monedaOrigen,
                monedaDestino,
                exchangeRate
        )).thenReturn(conversion);

        when(conversionRepository.save(conversion))
                .thenReturn(conversion);

        when(conversionMapper.toResponse(conversion))
                .thenReturn(response);

        applicationService.convert(request);

        verify(exchangeRateProvider, times(1))
                .getExchangeRate(
                        new CurrencyCode("USD"),
                        new CurrencyCode("PEN")
                );
    }

    @Test
    void shouldSaveConversionAfterDomainCalculation() {
        when(exchangeRateProvider.getExchangeRate(
                monedaOrigen, monedaDestino
        )).thenReturn(exchangeRate);

        when(conversionDomainService.convert(
                request.monto(),
                monedaOrigen,
                monedaDestino,
                exchangeRate
        )).thenReturn(conversion);

        when(conversionRepository.save(conversion))
                .thenReturn(conversion);

        when(conversionMapper.toResponse(conversion))
                .thenReturn(response);

        applicationService.convert(request);

        var order = inOrder(
                exchangeRateProvider,
                conversionDomainService,
                conversionRepository,
                conversionMapper
        );

        order.verify(exchangeRateProvider)
                .getExchangeRate(monedaOrigen, monedaDestino);

        order.verify(conversionDomainService)
                .convert(
                        request.monto(),
                        monedaOrigen,
                        monedaDestino,
                        exchangeRate
                );

        order.verify(conversionRepository).save(conversion);
        order.verify(conversionMapper).toResponse(conversion);
    }

    @Test
    void shouldReturnMappedResponse() {
        when(exchangeRateProvider.getExchangeRate(
                monedaOrigen, monedaDestino
        )).thenReturn(exchangeRate);

        when(conversionDomainService.convert(
                request.monto(),
                monedaOrigen,
                monedaDestino,
                exchangeRate
        )).thenReturn(conversion);

        when(conversionRepository.save(conversion))
                .thenReturn(conversion);

        when(conversionMapper.toResponse(conversion))
                .thenReturn(response);

        ConversionResponse result = applicationService.convert(request);

        assertEquals(new BigDecimal("350.00"), result.montoConvertido());
        assertEquals("USD", result.monedaOrigen());
        assertEquals("PEN", result.monedaDestino());
    }

    @Test
    void shouldNotSaveConversionWhenExchangeRateProviderFails() {
        when(exchangeRateProvider.getExchangeRate(
                monedaOrigen, monedaDestino
        )).thenThrow(new ExchangeRateNotFoundException(
                "Exchange rate not found"
        ));

        assertThrows(
                ExchangeRateNotFoundException.class,
                () -> applicationService.convert(request)
        );

        verify(conversionDomainService, never())
                .convert(any(), any(), any(), any());

        verify(conversionRepository, never()).save(any());
        verify(conversionMapper, never()).toResponse(any());
    }

    @Test
    void shouldNotSaveConversionWhenDomainServiceFails() {
        when(exchangeRateProvider.getExchangeRate(
                monedaOrigen, monedaDestino
        )).thenReturn(exchangeRate);

        when(conversionDomainService.convert(
                request.monto(),
                monedaOrigen,
                monedaDestino,
                exchangeRate
        )).thenThrow(new IllegalArgumentException(
                "Invalid conversion"
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.convert(request)
        );

        verify(conversionRepository, never()).save(any());
        verify(conversionMapper, never()).toResponse(any());
    }

    @Test
    void shouldNotMapResponseWhenPersistenceFails() {
        when(exchangeRateProvider.getExchangeRate(
                monedaOrigen, monedaDestino
        )).thenReturn(exchangeRate);

        when(conversionDomainService.convert(
                request.monto(),
                monedaOrigen,
                monedaDestino,
                exchangeRate
        )).thenReturn(conversion);

        when(conversionRepository.save(conversion))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> applicationService.convert(request)
        );

        verify(conversionMapper, never()).toResponse(any());
    }
}
