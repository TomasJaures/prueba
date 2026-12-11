package cl.ufro.isoft.rickmorty.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * RestClient para RickandmortyApi. La URL base y los timeouts se leen de
 * application.properties (rickandmorty-api.*). Generado por Springok.
 */
@Configuration
public class RickandmortyApiClientConfig {

    @Bean
    public RestClient rickandmortyApiRestClient(
            @Value("${rickandmorty-api.base-url}") String baseUrl,
            @Value("${rickandmorty-api.connect-timeout-ms:5000}") long connectTimeoutMs,
            @Value("${rickandmorty-api.read-timeout-ms:10000}") long readTimeoutMs) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
