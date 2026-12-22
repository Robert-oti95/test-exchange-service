package pe.test.exchange.infrastructure.config;

import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class ResilienceConfiguration {

    @Bean
    public RetryRegistry retryRegistry() {

        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofSeconds(1))
                .retryOnException(exception ->
                        exception instanceof RetryableException
                        || (exception instanceof FeignException feignException
                            && (feignException.status() == 429
                                || feignException.status() >= 500))
                )
                .build();

        return RetryRegistry.of(config);
    }

    @Bean
    public Retry exchangeRateRetry(RetryRegistry retryRegistry) {
        return retryRegistry.retry("exchangeRateApi");
    }
}