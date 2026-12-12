package cl.fuma.tienda.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.fuma.tienda.dto.SolicitudContacto;
import cl.fuma.tienda.exception.DatosInvalidosException;
import cl.fuma.tienda.exception.RecursoNoEncontradoException;
import cl.fuma.tienda.model.MensajeContacto;
import cl.fuma.tienda.repository.MensajeContactoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Pruebas unitarias de ContactoService con el repositorio simulado.
@ExtendWith(MockitoExtension.class)
class ContactoServiceTest {

    @Mock
    private MensajeContactoRepository mensajeContactoRepository;

    @InjectMocks
    private ContactoService contactoService;

    private SolicitudContacto solicitud(String nombre, String correo, String comentario) {
        SolicitudContacto solicitud = new SolicitudContacto();
        solicitud.setNombre(nombre);
        solicitud.setCorreo(correo);
        solicitud.setComentario(comentario);
        return solicitud;
    }

    @Test
    void enviarGuardaElMensajeSinLeerYConElCorreoEnMinuscula() {
        when(mensajeContactoRepository.save(any(MensajeContacto.class))).thenAnswer(llamada -> llamada.getArgument(0));

        MensajeContacto mensaje = contactoService.enviar(solicitud(" Ana ", "Ana@Gmail.com", " Hola "));

        assertEquals("Ana", mensaje.getNombre());
        assertEquals("ana@gmail.com", mensaje.getCorreo());
        assertEquals("Hola", mensaje.getComentario());
        assertFalse(mensaje.isLeido());
    }

    @Test
    void elCorreoEsOpcional() {
        when(mensajeContactoRepository.save(any(MensajeContacto.class))).thenAnswer(llamada -> llamada.getArgument(0));

        assertNull(contactoService.enviar(solicitud("Ana", "", "Hola")).getCorreo());
    }

    @Test
    void datosInvalidosNoSeGuardan() {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> contactoService.enviar(solicitud("a".repeat(101), "x@yahoo.com", null)));

        assertEquals(3, error.getErrores().size());
        verify(mensajeContactoRepository, never()).save(any());
    }

    @Test
    void marcarUnMensajeQueNoExisteLanzaNoEncontrado() {
        when(mensajeContactoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> contactoService.marcarLeido(9L, true));
    }
}
