package cl.fuma.tienda.dto;

import cl.fuma.tienda.model.MensajeContacto;
import java.time.LocalDateTime;

// Mensaje de contacto tal como lo ve el administrador.
public record MensajeContactoRespuesta(
        Long id,
        String nombre,
        String correo,
        String comentario,
        LocalDateTime fecha,
        boolean leido) {

    public static MensajeContactoRespuesta desde(MensajeContacto mensaje) {
        return new MensajeContactoRespuesta(mensaje.getId(), mensaje.getNombre(), mensaje.getCorreo(),
                mensaje.getComentario(), mensaje.getFecha(), mensaje.isLeido());
    }
}
