package cl.ufro.isoft.rickmorty.util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.function.Function;

/**
 * Ejecuta tareas en paralelo con un máximo de concurrencia
 * (hilos virtuales de Java 21). Generado por Springok.
 */
public final class ParallelUtils {

    private ParallelUtils() {
    }

    /**
     * Aplica la función a cada elemento en paralelo y devuelve los resultados en el mismo orden.
     * Si alguna tarea falla, se lanza su excepción.
     */
    public static <T, R> List<R> map(List<T> items, Function<T, R> function, int maxConcurrency) {
        Semaphore permits = new Semaphore(Math.max(1, maxConcurrency));

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<R>> futures = new ArrayList<>(items.size());

            for (T item : items) {
                futures.add(executor.submit(() -> {
                    permits.acquire();
                    try {
                        return function.apply(item);
                    } finally {
                        permits.release();
                    }
                }));
            }

            return collect(futures);
        }
    }

    private static <R> List<R> collect(List<Future<R>> futures) {
        List<R> results = new ArrayList<>(futures.size());

        try {
            for (Future<R> future : futures) {
                results.add(future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Tarea interrumpida", e);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException(e.getCause());
        }

        return results;
    }
}
