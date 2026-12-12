package cl.fuma.tienda.service;

import cl.fuma.tienda.dto.SolicitudContacto;
import cl.fuma.tienda.exception.DatosInvalidosException;
import cl.fuma.tienda.exception.RecursoNoEncontradoException;
import cl.fuma.tienda.model.MensajeContacto;
import cl.fuma.tienda.repository.MensajeContactoRepository;
import cl.fuma.tienda.util.ValidadorCorreo;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Lógica del formulario de contacto. Reglas del enunciado (las mismas de validarContacto() del frontend):
//   nombre obligatorio (máximo 100), correo opcional (máximo 100 y dominio permitido),
//   comentario obligatorio (máximo 500).
@Service
public class ContactoService {

    private final MensajeContactoRepository mensajeContactoRepository;

    public ContactoService(MensajeContactoRepository mensajeContactoRepository) {
        this.mensajeContactoRepository = mensajeContactoRepository;
    }

    @Transactional
    public MensajeContacto enviar(SolicitudContacto solicitud) {
        validar(solicitud);
        MensajeContacto mensaje = new MensajeContacto();
        mensaje.setNombre(solicitud.getNombre().trim());
        mensaje.setCorreo(esVacio(solicitud.getCorreo()) ? null : solicitud.getCorreo().trim().toLowerCase());
        mensaje.setComentario(solicitud.getComentario().trim());
        mensaje.setFecha(LocalDateTime.now());
        mensaje.setLeido(false);
        return mensajeContactoRepository.save(mensaje);
    }

    public List<MensajeContacto> listar() {
        return mensajeContactoRepository.findAllByOrderByFechaDescIdDesc();
    }

    public long contarNoLeidos() {
        return mensajeContactoRepository.countByLeidoFalse();
    }

    @Transactional
    public MensajeContacto marcarLeido(Long id, boolean leido) {
        MensajeContacto mensaje = buscarPorId(id);
        mensaje.setLeido(leido);
        return mensajeContactoRepository.save(mensaje);
    }

    @Transactional
    public void eliminar(Long id) {
        mensajeContactoRepository.delete(buscarPorId(id));
    }

    private MensajeContacto buscarPorId(Long id) {
        return mensajeContactoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el mensaje " + id + "."));
    }

    private void validar(SolicitudContacto solicitud) {
        Map<String, String> errores = new HashMap<>();
        if (esVacio(solicitud.getNombre())) {
            errores.put("nombre", "Ingresa tu nombre.");
        } else if (solicitud.getNombre().trim().length() > 100) {
            errores.put("nombre", "El nombre puede tener como máximo 100 caracteres.");
        }
        if (!esVacio(solicitud.getCorreo()) && !ValidadorCorreo.esValido(solicitud.getCorreo())) {
            errores.put("correo", "Usa un correo @duoc.cl, @profesor.duoc.cl o @gmail.com (máximo 100 caracteres).");
        }
        if (esVacio(solicitud.getComentario())) {
            errores.put("comentario", "Escribe tu comentario.");
        } else if (solicitud.getComentario().trim().length() > 500) {
            errores.put("comentario", "El comentario puede tener como máximo 500 caracteres.");
        }
        if (!errores.isEmpty()) {
            throw new DatosInvalidosException(errores);
        }
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
