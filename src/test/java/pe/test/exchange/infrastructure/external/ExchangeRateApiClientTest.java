
package pe.test.exchange.infrastructure.external;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import feign.FeignException;
import feign.codec.DecodeException;

import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "exchange-rate.api.key=test-api-key"
})
class ExchangeRateApiClientTest {

    private static final MockWebServer mockWebServer =
            createMockWebServer();

    private static MockWebServer createMockWebServer() {
        try {
            MockWebServer server = new MockWebServer();
            server.start();
            return server;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Autowired
    private ExchangeRateApiClient exchangeRateApiClient;

    @DynamicPropertySource
    static void configureProperties(
            DynamicPropertyRegistry registry
    ) {
        registry.add(
                "exchange-rate.api.base-url",
                () -> mockWebServer.url("/").toString()
        );
    }

    @BeforeEach
    void resetServer() {
        mockWebServer.getDispatcher();
    }

    @AfterAll
    static void shutdown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void shouldDeserializeSuccessfulApiResponse()
            throws Exception {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody("""
                                {
                                    "result": "success",
                                    "base_code": "USD",
                                    "conversion_rates": {
                                        "PEN": 3.5000,
                                        "EUR": 0.8500
                                    }
                                }
                                """)
        );

        ExchangeRateApiResponse response =
                exchangeRateApiClient.getLatestRates(
                        "test-api-key",
                        "USD"
                );

        assertNotNull(response);
        assertEquals("success", response.result());
        assertEquals("USD", response.baseCode());

        assertEquals(
                0,
                new BigDecimal("3.5000").compareTo(
                        response.conversionRates().get("PEN")
                )
        );
    }

    @Test
    void shouldSendCorrectApiKeyAndBaseCurrency()
            throws Exception {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody("""
                                {
                                    "result": "success",
                                    "base_code": "USD",
                                    "conversion_rates": {
                                        "PEN": 3.5000
                                    }
                                }
                                """)
        );

        exchangeRateApiClient.getLatestRates(
                "test-api-key",
                "USD"
        );

        RecordedRequest request =
                mockWebServer.takeRequest(1, TimeUnit.SECONDS);

        assertNotNull(request);
        assertEquals(
                "/test-api-key/latest/USD",
                request.getPath()
        );
        assertEquals("GET", request.getMethod());
    }

    @Test
    void shouldThrowFeignExceptionWhenServerReturns500() {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(500)
                        .setBody("Internal Server Error")
        );

        assertThrows(
                FeignException.class,
                () -> exchangeRateApiClient.getLatestRates(
                        "test-api-key",
                        "USD"
                )
        );
    }

    @Test
    void shouldThrowDecodeExceptionWhenJsonIsInvalid() {

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody("""
                                {
                                    "result":
                                """)
        );

        assertThrows(
                DecodeException.class,
                () -> exchangeRateApiClient.getLatestRates(
                        "test-api-key",
                        "USD"
                )
        );
    }
}
