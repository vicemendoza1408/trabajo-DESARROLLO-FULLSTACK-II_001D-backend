package cl.fuma.tienda.controller;

import cl.fuma.tienda.dto.SolicitudUsuario;
import cl.fuma.tienda.dto.UsuarioRespuesta;
import cl.fuma.tienda.model.Usuario;
import cl.fuma.tienda.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Mantenedor de usuarios del panel de administración (CRUD). Todos los endpoints son solo para ADMIN
// (la regla está en ConfiguracionSeguridad). Nunca se devuelve la contraseña.
@RestController
@RequestMapping("/api/v1/usuarios")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuarios", description = "Mantenedor de usuarios (solo administrador)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Lista todos los usuarios")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios")
    @ApiResponse(responseCode = "403", description = "Solo el administrador puede verla")
    public List<UsuarioRespuesta> listar() {
        return usuarioService.listar().stream().map(UsuarioRespuesta::desde).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un usuario por su id")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "404", description = "No existe el usuario")
    public UsuarioRespuesta buscarPorId(@PathVariable Long id) {
        return UsuarioRespuesta.desde(usuarioService.buscarPorId(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un usuario con cualquier rol")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos, RUN o correo repetido")
    public UsuarioRespuesta crear(@RequestBody SolicitudUsuario solicitud) {
        return UsuarioRespuesta.desde(usuarioService.crear(solicitud));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un usuario (contraseña vacía = no cambiarla)")
    @ApiResponse(responseCode = "200", description = "Usuario actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "No existe el usuario")
    public UsuarioRespuesta actualizar(@PathVariable Long id, @RequestBody SolicitudUsuario solicitud) {
        return UsuarioRespuesta.desde(usuarioService.actualizar(id, solicitud));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un usuario (no se puede eliminar a sí mismo ni a quien tiene compras)")
    @ApiResponse(responseCode = "204", description = "Usuario eliminado")
    @ApiResponse(responseCode = "400", description = "Es el propio usuario o tiene compras")
    @ApiResponse(responseCode = "404", description = "No existe el usuario")
    public void eliminar(@PathVariable Long id,
                         @Parameter(hidden = true) @AuthenticationPrincipal Usuario solicitante) {
        usuarioService.eliminar(id, solicitante);
    }
}
