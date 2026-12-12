package cl.fuma.tienda.controller;

import cl.fuma.tienda.dto.MensajeContactoRespuesta;
import cl.fuma.tienda.dto.SolicitudContacto;
import cl.fuma.tienda.service.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Mensajes de contacto: cualquiera puede enviar uno (POST); solo el administrador los lee y gestiona.
@RestController
@RequestMapping("/api/v1/contacto")
@Tag(name = "Contacto", description = "Mensajes enviados desde la página Contacto")
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Envía un mensaje de contacto (público)")
    @ApiResponse(responseCode = "201", description = "Mensaje recibido")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    public MensajeContactoRespuesta enviar(@RequestBody SolicitudContacto solicitud) {
        return MensajeContactoRespuesta.desde(contactoService.enviar(solicitud));
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Lista los mensajes, del más nuevo al más antiguo (solo administrador)")
    @ApiResponse(responseCode = "200", description = "Lista de mensajes")
    @ApiResponse(responseCode = "403", description = "Solo el administrador puede verlos")
    public List<MensajeContactoRespuesta> listar() {
        return contactoService.listar().stream().map(MensajeContactoRespuesta::desde).toList();
    }

    @GetMapping("/no-leidos")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cantidad de mensajes sin leer (solo administrador)")
    public Map<String, Long> contarNoLeidos() {
        return Map.of("cantidad", contactoService.contarNoLeidos());
    }

    @PatchMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Marca un mensaje como leído o no leído (solo administrador)")
    @ApiResponse(responseCode = "200", description = "Mensaje actualizado")
    @ApiResponse(responseCode = "404", description = "No existe el mensaje")
    public MensajeContactoRespuesta marcarLeido(@PathVariable Long id,
                                                @RequestParam(defaultValue = "true") boolean leido) {
        return MensajeContactoRespuesta.desde(contactoService.marcarLeido(id, leido));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un mensaje (solo administrador)")
    @ApiResponse(responseCode = "204", description = "Mensaje eliminado")
    @ApiResponse(responseCode = "404", description = "No existe el mensaje")
    public void eliminar(@PathVariable Long id) {
        contactoService.eliminar(id);
    }
}
