package cl.duoc.costostock.proveedores.exception;

import org.springframework.http.HttpStatus;

/** Error de negocio con el codigo HTTP que debe recibir la app. */
public class ApiException extends RuntimeException {

    private final HttpStatus estado;

    public ApiException(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() { return estado; }
}
