package cl.fuma.tienda.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.fuma.tienda.dto.SolicitudUsuario;
import cl.fuma.tienda.exception.DatosInvalidosException;
import cl.fuma.tienda.model.Rol;
import cl.fuma.tienda.model.Usuario;
import cl.fuma.tienda.repository.BoletaRepository;
import cl.fuma.tienda.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

// Pruebas unitarias de UsuarioService con repositorios simulados (Mockito).
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private BoletaRepository boletaRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private SolicitudUsuario solicitudValida() {
        SolicitudUsuario solicitud = new SolicitudUsuario();
        solicitud.setRun("12.345.678-5");
        solicitud.setNombre(" Ana ");
        solicitud.setApellidos("Pérez Soto");
        solicitud.setCorreo("Ana@Gmail.com");
        solicitud.setContrasena("clave1");
        solicitud.setTelefono("9 1234 5678");
        solicitud.setFechaNacimiento(LocalDate.of(2000, 5, 10));
        solicitud.setRegion("Región de Valparaíso");
        solicitud.setComuna("Viña del Mar");
        solicitud.setDireccion("Av. Libertad 100");
        solicitud.setRol("VENDEDOR");
        return solicitud;
    }

    private Usuario usuarioConId(long id) {
        Usuario usuario = new Usuario("Ana", "ana@gmail.com", "hash", null, "Calle 1", Rol.CLIENTE);
        usuario.setId(id);
        return usuario;
    }

    @Test
    void crearNormalizaLosDatosYCifraLaContrasena() {
        when(usuarioRepository.findByRun(any())).thenReturn(Optional.empty());
        when(usuarioRepository.findByCorreo(any())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("clave1")).thenReturn("HASH");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        Usuario creado = usuarioService.crear(solicitudValida());

        assertEquals("123456785", creado.getRun());
        assertEquals("Ana", creado.getNombre());
        assertEquals("ana@gmail.com", creado.getCorreo());
        assertEquals("912345678", creado.getTelefono());
        assertEquals("HASH", creado.getContrasena());
        assertEquals(Rol.VENDEDOR, creado.getRol());
    }

    @Test
    void registrarSiempreCreaUnCliente() {
        when(usuarioRepository.findByRun(any())).thenReturn(Optional.empty());
        when(usuarioRepository.findByCorreo(any())).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        SolicitudUsuario solicitud = solicitudValida();
        solicitud.setRol("ADMIN");

        assertEquals(Rol.CLIENTE, usuarioService.registrar(solicitud).getRol());
    }

    @Test
    void datosVaciosDevuelvenUnErrorPorCampo() {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> usuarioService.crear(new SolicitudUsuario()));

        for (String campo : new String[] {"run", "nombre", "apellidos", "correo", "contrasena",
                "region", "comuna", "direccion", "rol"}) {
            assertTrue(error.getErrores().containsKey(campo), "Falta el error de " + campo);
        }
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void reglasDeLargoDominioYFormato() {
        SolicitudUsuario solicitud = solicitudValida();
        solicitud.setRun("123456789");
        solicitud.setNombre("a".repeat(51));
        solicitud.setApellidos("b".repeat(101));
        solicitud.setCorreo("ana@hotmail.com");
        solicitud.setContrasena("123");
        solicitud.setTelefono("12345");
        solicitud.setFechaNacimiento(LocalDate.now().plusDays(1));
        solicitud.setDireccion("c".repeat(301));
        solicitud.setRol("JEFE");

        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> usuarioService.crear(solicitud));

        assertEquals(9, error.getErrores().size());
    }

    @Test
    void noSePuedeRepetirRunNiCorreoDeOtroUsuario() {
        when(usuarioRepository.findByRun("123456785")).thenReturn(Optional.of(usuarioConId(7)));
        when(usuarioRepository.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(usuarioConId(7)));

        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> usuarioService.crear(solicitudValida()));

        assertTrue(error.getErrores().containsKey("run"));
        assertTrue(error.getErrores().containsKey("correo"));
    }

    @Test
    void alEditarSinContrasenaSeMantieneLaAnteriorYSuPropioRunNoCuentaComoRepetido() {
        Usuario existente = usuarioConId(7);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByRun("123456785")).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByCorreo("ana@gmail.com")).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        SolicitudUsuario solicitud = solicitudValida();
        solicitud.setContrasena("");

        Usuario editado = usuarioService.actualizar(7L, solicitud);

        assertEquals("hash", editado.getContrasena());
        assertEquals(Rol.VENDEDOR, editado.getRol());
    }

    @Test
    void alEditarConContrasenaNuevaSeCifra() {
        Usuario existente = usuarioConId(7);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByRun(any())).thenReturn(Optional.empty());
        when(usuarioRepository.findByCorreo(any())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("nueva")).thenReturn("HASH2");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        SolicitudUsuario solicitud = solicitudValida();
        solicitud.setContrasena("nueva");

        assertEquals("HASH2", usuarioService.actualizar(7L, solicitud).getContrasena());
    }

    @Test
    void nadiePuedeEliminarseASiMismo() {
        Usuario admin = usuarioConId(1);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(DatosInvalidosException.class, () -> usuarioService.eliminar(1L, admin));
        verify(usuarioRepository, never()).delete(any());
    }

    @Test
    void noSeEliminaAUnUsuarioConCompras() {
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuarioConId(7)));
        when(boletaRepository.existsByUsuarioId(7L)).thenReturn(true);

        assertThrows(DatosInvalidosException.class, () -> usuarioService.eliminar(7L, usuarioConId(1)));
        verify(usuarioRepository, never()).delete(any());
    }

    @Test
    void eliminarUnUsuarioSinCompras() {
        Usuario usuario = usuarioConId(7);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(boletaRepository.existsByUsuarioId(7L)).thenReturn(false);

        usuarioService.eliminar(7L, usuarioConId(1));

        verify(usuarioRepository).delete(usuario);
    }
}
