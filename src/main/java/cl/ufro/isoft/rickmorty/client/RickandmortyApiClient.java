package cl.ufro.isoft.rickmorty.client;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import cl.ufro.isoft.rickmorty.util.ParallelUtils;

/**
 * Cliente HTTP para RickandmortyApi (https://rickandmortyapi.com/api).
 * La configuración está en application.properties (rickandmorty-api.*).
 * Generado por Springok.
 */
@Component
public class RickandmortyApiClient {

    private final RestClient restClient;
    private final int maxConcurrency;

    public RickandmortyApiClient(@Qualifier("rickandmortyApiRestClient") RestClient restClient,
            @Value("${rickandmorty-api.max-concurrency:10}") int maxConcurrency) {
        this.restClient = restClient;
        this.maxConcurrency = maxConcurrency;
    }

    /**
     * GET que convierte la respuesta en la clase indicada.
     * Ejemplo: get("/products/{id}", ProductResponse.class, 25)
     */
    public <T> T get(String path, Class<T> type, Object... uriVariables) {
        return restClient.get()
                .uri(path, uriVariables)
                .retrieve()
                .body(type);
    }

    /**
     * GET para tipos genéricos, por ejemplo listas:
     * get("/items", new ParameterizedTypeReference<List<ItemResponse>>() {})
     */
    public <T> T get(String path, ParameterizedTypeReference<T> type, Object... uriVariables) {
        return restClient.get()
                .uri(path, uriVariables)
                .retrieve()
                .body(type);
    }

    /**
     * Igual que get(), pero devuelve Optional.empty() si la API responde 404.
     * Útil para responder 404 propio cuando el recurso no existe.
     */
    public <T> Optional<T> find(String path, Class<T> type, Object... uriVariables) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri(path, uriVariables)
                    .retrieve()
                    .body(type));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    /**
     * POST que envía el body como JSON y convierte la respuesta en la clase indicada.
     * Ejemplo: post("/products", new ProductRequest("Mouse", 9990), ProductResponse.class)
     */
    public <T> T post(String path, Object body, Class<T> type, Object... uriVariables) {
        return restClient.post()
                .uri(path, uriVariables)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(type);
    }

    /**
     * PUT que reemplaza el recurso con el body (JSON).
     * Ejemplo: put("/products/{id}", request, ProductResponse.class, 25)
     */
    public <T> T put(String path, Object body, Class<T> type, Object... uriVariables) {
        return restClient.put()
                .uri(path, uriVariables)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(type);
    }

    /**
     * PATCH que modifica solo los campos enviados en el body (JSON).
     * Ejemplo: patch("/products/{id}", Map.of("price", 7990), ProductResponse.class, 25)
     */
    public <T> T patch(String path, Object body, Class<T> type, Object... uriVariables) {
        return restClient.patch()
                .uri(path, uriVariables)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(type);
    }

    /**
     * DELETE del recurso indicado.
     * Ejemplo: delete("/products/{id}", 25)
     */
    public void delete(String path, Object... uriVariables) {
        restClient.delete()
                .uri(path, uriVariables)
                .retrieve()
                .toBodilessEntity();
    }

    /**
     * Aplica la función a cada elemento en paralelo (máximo rickandmorty-api.max-concurrency a la vez)
     * y devuelve los resultados en el mismo orden. Llamando a este cliente dentro de la
     * función se aprovecha la caché. Ejemplo:
     *
     * List<ProductResponse> products = apiClient.parallel(ids,
     *         id -> apiClient.get("/products/{id}", ProductResponse.class, id));
     */
    public <T, R> List<R> parallel(List<T> items, Function<T, R> function) {
        return ParallelUtils.map(items, function, maxConcurrency);
    }
}
