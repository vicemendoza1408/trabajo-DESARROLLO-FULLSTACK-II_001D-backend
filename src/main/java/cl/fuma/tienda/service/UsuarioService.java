package cl.fuma.tienda.service;

import cl.fuma.tienda.dto.SolicitudUsuario;
import cl.fuma.tienda.exception.DatosInvalidosException;
import cl.fuma.tienda.exception.RecursoNoEncontradoException;
import cl.fuma.tienda.model.Rol;
import cl.fuma.tienda.model.Usuario;
import cl.fuma.tienda.repository.BoletaRepository;
import cl.fuma.tienda.repository.UsuarioRepository;
import cl.fuma.tienda.util.ValidadorCorreo;
import cl.fuma.tienda.util.ValidadorRun;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Lógica de los usuarios: registro desde la tienda y mantenedor del administrador (CRUD).
// Las reglas son las del enunciado (Anexo 1) y son las mismas de validarUsuario() del frontend.
@Service
public class UsuarioService {

    private static final int CONTRASENA_MINIMO = 4;
    private static final int CONTRASENA_MAXIMO = 10;

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, BoletaRepository boletaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.boletaRepository = boletaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- Consultas ----------

    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByIdAsc();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + id + "."));
    }

    // ---------- Registro (público) ----------

    // Quien se registra desde la tienda siempre queda como CLIENTE, aunque envíe otro rol.
    @Transactional
    public Usuario registrar(SolicitudUsuario solicitud) {
        solicitud.setRol(Rol.CLIENTE.name());
        return crear(solicitud);
    }

    // ---------- Mantenedor (solo ADMIN) ----------

    @Transactional
    public Usuario crear(SolicitudUsuario solicitud) {
        validar(solicitud, null);
        Usuario usuario = new Usuario();
        copiarDatos(solicitud, usuario);
        usuario.setContrasena(passwordEncoder.encode(solicitud.getContrasena()));
        return usuarioRepository.save(usuario);
    }

    // Si la contraseña viene vacía se mantiene la anterior.
    @Transactional
    public Usuario actualizar(Long id, SolicitudUsuario solicitud) {
        Usuario usuario = buscarPorId(id);
        validar(solicitud, id);
        copiarDatos(solicitud, usuario);
        if (!esVacio(solicitud.getContrasena())) {
            usuario.setContrasena(passwordEncoder.encode(solicitud.getContrasena()));
        }
        return usuarioRepository.save(usuario);
    }

    // Reglas: nadie puede eliminarse a sí mismo (el administrador quedaría fuera del sistema)
    // y no se elimina a quien ya compró, para no perder el historial de boletas.
    @Transactional
    public void eliminar(Long id, Usuario solicitante) {
        Usuario usuario = buscarPorId(id);
        if (solicitante != null && usuario.getId().equals(solicitante.getId())) {
            throw new DatosInvalidosException("No puedes eliminar tu propio usuario.");
        }
        if (boletaRepository.existsByUsuarioId(id)) {
            throw new DatosInvalidosException("No se puede eliminar el usuario porque tiene compras registradas.");
        }
        usuarioRepository.delete(usuario);
    }

    // ---------- Métodos privados de apoyo ----------

    // idActual = null al crear; al editar es el id del usuario (para que su propio RUN y correo no cuenten como repetidos).
    // Junta todos los errores en un mapa (campo -> mensaje) y los lanza juntos, igual que el frontend.
    private void validar(SolicitudUsuario solicitud, Long idActual) {
        Map<String, String> errores = new HashMap<>();
        boolean esNuevo = idActual == null;

        if (esVacio(solicitud.getRun())) {
            errores.put("run", "Ingresa el RUN.");
        } else if (!ValidadorRun.esValido(solicitud.getRun())) {
            errores.put("run", "El RUN no es válido. Escríbelo sin puntos ni guion, por ejemplo 12345678K.");
        } else if (estaOcupado(usuarioRepository.findByRun(ValidadorRun.normalizar(solicitud.getRun())), idActual)) {
            errores.put("run", "Ya existe un usuario con ese RUN.");
        }

        if (esVacio(solicitud.getNombre())) {
            errores.put("nombre", "Ingresa el nombre.");
        } else if (solicitud.getNombre().trim().length() > 50) {
            errores.put("nombre", "El nombre puede tener como máximo 50 caracteres.");
        }

        if (esVacio(solicitud.getApellidos())) {
            errores.put("apellidos", "Ingresa los apellidos.");
        } else if (solicitud.getApellidos().trim().length() > 100) {
            errores.put("apellidos", "Los apellidos pueden tener como máximo 100 caracteres.");
        }

        if (!ValidadorCorreo.esValido(solicitud.getCorreo())) {
            errores.put("correo", "Usa un correo @duoc.cl, @profesor.duoc.cl o @gmail.com (máximo 100 caracteres).");
        } else if (estaOcupado(usuarioRepository.findByCorreo(solicitud.getCorreo().trim().toLowerCase()), idActual)) {
            errores.put("correo", "Ya existe un usuario con ese correo.");
        }

        String contrasena = solicitud.getContrasena();
        if (esNuevo && esVacio(contrasena)) {
            errores.put("contrasena", "Ingresa una contraseña.");
        } else if (!esVacio(contrasena)
                && (contrasena.length() < CONTRASENA_MINIMO || contrasena.length() > CONTRASENA_MAXIMO)) {
            errores.put("contrasena", "La contraseña debe tener entre 4 y 10 caracteres.");
        }

        if (!esVacio(solicitud.getTelefono())
                && !solicitud.getTelefono().replaceAll("\\s", "").matches("^9\\d{8}$")) {
            errores.put("telefono", "Ingresa un celular de 9 dígitos que comience con 9.");
        }

        if (solicitud.getFechaNacimiento() != null && solicitud.getFechaNacimiento().isAfter(LocalDate.now())) {
            errores.put("fechaNacimiento", "La fecha de nacimiento no puede ser futura.");
        }

        if (esVacio(solicitud.getRegion())) {
            errores.put("region", "Selecciona una región.");
        }
        if (esVacio(solicitud.getComuna())) {
            errores.put("comuna", "Selecciona una comuna.");
        }

        if (esVacio(solicitud.getDireccion())) {
            errores.put("direccion", "Ingresa la dirección.");
        } else if (solicitud.getDireccion().trim().length() > 300) {
            errores.put("direccion", "La dirección puede tener como máximo 300 caracteres.");
        }

        if (convertirRol(solicitud.getRol()) == null) {
            errores.put("rol", "Selecciona un tipo de usuario: administrador, vendedor o cliente.");
        }

        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }
    }

    // Un RUN o correo está ocupado si pertenece a OTRO usuario.
    private boolean estaOcupado(Optional<Usuario> encontrado, Long idActual) {
        return encontrado.isPresent() && !encontrado.get().getId().equals(idActual);
    }

    private Rol convertirRol(String rol) {
        if (rol == null) {
            return null;
        }
        try {
            return Rol.valueOf(rol.trim().toUpperCase());
        } catch (IllegalArgumentException error) {
            return null;
        }
    }

    private void copiarDatos(SolicitudUsuario solicitud, Usuario usuario) {
        usuario.setRun(ValidadorRun.normalizar(solicitud.getRun()));
        usuario.setNombre(solicitud.getNombre().trim());
        usuario.setApellidos(solicitud.getApellidos().trim());
        usuario.setCorreo(solicitud.getCorreo().trim().toLowerCase());
        usuario.setTelefono(esVacio(solicitud.getTelefono()) ? null : solicitud.getTelefono().replaceAll("\\s", ""));
        usuario.setFechaNacimiento(solicitud.getFechaNacimiento());
        usuario.setRegion(solicitud.getRegion().trim());
        usuario.setComuna(solicitud.getComuna().trim());
        usuario.setDireccion(solicitud.getDireccion().trim());
        usuario.setRol(convertirRol(solicitud.getRol()));
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
