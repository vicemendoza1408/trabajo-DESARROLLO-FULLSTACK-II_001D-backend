package cl.fuma.tienda.dto;

import cl.fuma.tienda.model.Usuario;
import java.time.LocalDate;

// Datos del usuario que el backend entrega al frontend.
// A propósito NO incluye la contraseña (ni siquiera cifrada): lo que no se envía no se puede filtrar.
public record UsuarioRespuesta(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        String telefono,
        LocalDate fechaNacimiento,
        String region,
        String comuna,
        String direccion,
        String rol) {

    // Convierte la entidad Usuario (tabla) en la respuesta que se envía.
    public static UsuarioRespuesta desde(Usuario usuario) {
        return new UsuarioRespuesta(
                usuario.getId(),
                usuario.getRun(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getFechaNacimiento(),
                usuario.getRegion(),
                usuario.getComuna(),
                usuario.getDireccion(),
                usuario.getRol().name());
    }
}
