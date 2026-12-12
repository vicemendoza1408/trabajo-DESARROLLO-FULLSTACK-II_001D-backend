package cl.fuma.tienda.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

// Pruebas de integración del registro y del mantenedor de usuarios (base H2 en memoria).
class UsuarioApiTest extends BaseApiTest {

    private String usuarioJson(String run, String correo, String rol) {
        return """
                {"run":"%s","nombre":"Ana","apellidos":"Pérez","correo":"%s","contrasena":"clave1",
                 "region":"Región de Valparaíso","comuna":"Valparaíso","direccion":"Calle 1","rol":"%s"}
                """.formatted(run, correo, rol);
    }

    @Test
    void registroCreaUnClienteYEntregaSuToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("156782343", "registro@gmail.com", "ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.usuario.contrasena").doesNotExist());
    }

    @Test
    void registroConDatosInvalidosDa400ConErroresPorCampo() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("123", "ana@hotmail.com", "CLIENTE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.run").exists())
                .andExpect(jsonPath("$.errores.correo").exists());
    }

    @Test
    void soloElAdministradorUsaElMantenedor() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(tokenVendedor())))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(tokenCliente())))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/usuarios").header("Authorization", bearer(tokenAdmin())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contrasena").doesNotExist());
    }

    @Test
    void crudCompletoDeUnUsuario() throws Exception {
        String admin = bearer(tokenAdmin());

        String creado = mockMvc.perform(post("/api/v1/usuarios").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("187654327", "nuevo.vendedor@duoc.cl", "VENDEDOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("VENDEDOR"))
                .andReturn().getResponse().getContentAsString();
        int id = leerEntero(creado, "$.id");

        mockMvc.perform(get("/api/v1/usuarios/" + id).header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.run").value("187654327"));

        mockMvc.perform(put("/api/v1/usuarios/" + id).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("187654327", "nuevo.vendedor@duoc.cl", "CLIENTE")
                                .replace("\"clave1\"", "\"\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CLIENTE"));

        mockMvc.perform(delete("/api/v1/usuarios/" + id).header("Authorization", admin))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/usuarios/" + id).header("Authorization", admin))
                .andExpect(status().isNotFound());
    }

    @Test
    void elAdministradorNoPuedeEliminarse() throws Exception {
        String admin = bearer(tokenAdmin());
        String yo = mockMvc.perform(get("/api/v1/auth/me").header("Authorization", admin))
                .andReturn().getResponse().getContentAsString();

        mockMvc.perform(delete("/api/v1/usuarios/" + leerEntero(yo, "$.id")).header("Authorization", admin))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cadaUsuarioVeSoloSusComprasEnMias() throws Exception {
        String registro = mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioJson("201234565", "sin.compras@gmail.com", "CLIENTE")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String tokenNuevo = com.jayway.jsonpath.JsonPath.read(registro, "$.token");

        mockMvc.perform(get("/api/v1/boletas/mias").header("Authorization", bearer(tokenNuevo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/v1/boletas/mias")).andExpect(status().isUnauthorized());
    }
}
