package cl.ufro.isoft.rickmorty.exception;

/**
 * Se lanza cuando el recurso pedido no existe; se responde como HTTP 404.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
