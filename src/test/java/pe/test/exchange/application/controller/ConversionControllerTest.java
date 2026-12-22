
package pe.test.exchange.application.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import pe.test.exchange.application.dto.ConversionRequest;
import pe.test.exchange.application.dto.ConversionResponse;
import pe.test.exchange.application.service.ConversionApplicationService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConversionController.class)
class ConversionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConversionApplicationService conversionService;

    @Test
    void shouldReturn200WhenConversionIsSuccessful() throws Exception {

        ConversionResponse response = new ConversionResponse(
                new BigDecimal("100.00"),
                new BigDecimal("350.00"),
                "USD",
                "PEN",
                new BigDecimal("3.5000"),
                LocalDateTime.of(2026, 12, 22, 10, 30)
        );

        when(conversionService.convert(any(ConversionRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/conversion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "monto": 100,
                                    "monedaOrigen": "USD",
                                    "monedaDestino": "PEN"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.monto").value(100.00))
                .andExpect(jsonPath("$.montoConvertido").value(350.00))
                .andExpect(jsonPath("$.monedaOrigen").value("USD"))
                .andExpect(jsonPath("$.monedaDestino").value("PEN"))
                .andExpect(jsonPath("$.tipoCambio").value(3.5))
                .andExpect(jsonPath("$.fechaOperacion").exists());

        verify(conversionService, times(1))
                .convert(any(ConversionRequest.class));
    }

    @Test
    void shouldReturn400WhenAmountIsZero() throws Exception {

        mockMvc.perform(post("/api/conversion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "monto": 0,
                                    "monedaOrigen": "USD",
                                    "monedaDestino": "PEN"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(conversionService);
    }

    @Test
    void shouldReturn400WhenAmountIsNegative() throws Exception {

        mockMvc.perform(post("/api/conversion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "monto": -10,
                                    "monedaOrigen": "USD",
                                    "monedaDestino": "PEN"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(conversionService);
    }

    @Test
    void shouldReturn400WhenCurrencyCodeHasInvalidFormat()
            throws Exception {

        mockMvc.perform(post("/api/conversion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "monto": 100,
                                    "monedaOrigen": "US",
                                    "monedaDestino": "PEN"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(conversionService);
    }

    @Test
    void shouldReturn400WhenCurrencyIsBlank() throws Exception {

        mockMvc.perform(post("/api/conversion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "monto": 100,
                                    "monedaOrigen": "",
                                    "monedaDestino": "PEN"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(conversionService);
    }

    @Test
    void shouldReturn400WhenRequiredFieldIsMissing()
            throws Exception {

        mockMvc.perform(post("/api/conversion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "monedaOrigen": "USD",
                                    "monedaDestino": "PEN"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(conversionService);
    }

    @Test
    void shouldReturn400WhenRequestBodyIsMalformed()
            throws Exception {

        mockMvc.perform(post("/api/conversion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "monto": 100,
                                    "monedaOrigen": "USD",
                                    "monedaDestino":
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(conversionService);
    }
}
