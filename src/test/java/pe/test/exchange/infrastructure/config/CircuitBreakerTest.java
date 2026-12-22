
package pe.test.exchange.infrastructure.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class CircuitBreakerTest {

    private CircuitBreaker circuitBreaker;

    @BeforeEach
    void setUp() {

        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(4)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMillis(100))
                .permittedNumberOfCallsInHalfOpenState(2)
                .automaticTransitionFromOpenToHalfOpenEnabled(false)
                .build();

        CircuitBreakerRegistry registry =
                CircuitBreakerRegistry.of(config);

        circuitBreaker = registry.circuitBreaker("exchangeRateApiTest");
    }

    @Test
    void shouldStartInClosedState() {

        assertEquals(
                CircuitBreaker.State.CLOSED,
                circuitBreaker.getState()
        );
    }

    @Test
    void shouldTransitionFromClosedToOpenAfterFailureThreshold() {

        for (int i = 0; i < 2; i++) {
            circuitBreaker.onError(
                    0,
                    TimeUnit.MILLISECONDS,
                    new RuntimeException("API error")
            );
        }

        for (int i = 0; i < 2; i++) {
            circuitBreaker.onSuccess(
                    0,
                    TimeUnit.MILLISECONDS
            );
        }

        assertEquals(
                CircuitBreaker.State.OPEN,
                circuitBreaker.getState()
        );
    }

    @Test
    void shouldTransitionFromOpenToHalfOpenAfterWaitDuration()
            throws InterruptedException {

        circuitBreaker.transitionToOpenState();

        Thread.sleep(150);

        circuitBreaker.tryAcquirePermission();

        assertEquals(
                CircuitBreaker.State.HALF_OPEN,
                circuitBreaker.getState()
        );
    }

    @Test
    void shouldTransitionFromHalfOpenToClosedAfterSuccessfulCalls() {

        circuitBreaker.transitionToOpenState();
        circuitBreaker.transitionToHalfOpenState();

        for (int i = 0; i < 2; i++) {
            circuitBreaker.onSuccess(
                    0,
                    TimeUnit.MILLISECONDS
            );
        }

        assertEquals(
                CircuitBreaker.State.CLOSED,
                circuitBreaker.getState()
        );
    }

    @Test
    void shouldTransitionFromHalfOpenToOpenAfterFailedCalls() {

        circuitBreaker.transitionToOpenState();
        circuitBreaker.transitionToHalfOpenState();

        // Primera llamada fallida.
        circuitBreaker.onError(
                0,
                TimeUnit.MILLISECONDS,
                new RuntimeException("API error")
        );

        // Segunda llamada fallida.
        circuitBreaker.onError(
                0,
                TimeUnit.MILLISECONDS,
                new RuntimeException("API error")
        );

        assertEquals(
                CircuitBreaker.State.OPEN,
                circuitBreaker.getState()
        );
    }
}
