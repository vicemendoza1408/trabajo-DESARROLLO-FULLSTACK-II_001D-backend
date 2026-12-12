package cl.fuma.tienda.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

// Pruebas de integración del formulario de contacto.
class ContactoApiTest extends BaseApiTest {

    private String enviar(String json) throws Exception {
        return mockMvc.perform(post("/api/v1/contacto").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void cualquieraPuedeEnviarUnMensajeYQuedaSinLeer() throws Exception {
        mockMvc.perform(post("/api/v1/contacto").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"correo\":\"ana@gmail.com\",\"comentario\":\"¿Tienen tallas XL?\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.leido").value(false))
                .andExpect(jsonPath("$.fecha").isNotEmpty());
    }

    @Test
    void mensajeInvalidoDa400ConErroresPorCampo() throws Exception {
        mockMvc.perform(post("/api/v1/contacto").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"correo\":\"ana@hotmail.com\",\"comentario\":\"" + "x".repeat(501) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.comentario").exists());
    }

    @Test
    void soloElAdministradorLeeLosMensajes() throws Exception {
        mockMvc.perform(get("/api/v1/contacto")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/contacto").header("Authorization", bearer(tokenVendedor())))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/contacto").header("Authorization", bearer(tokenAdmin())))
                .andExpect(status().isOk());
    }

    @Test
    void elAdministradorMarcaComoLeidoYElimina() throws Exception {
        String admin = bearer(tokenAdmin());
        int id = leerEntero(enviar("{\"nombre\":\"Luis\",\"comentario\":\"Hola\"}"), "$.id");

        mockMvc.perform(get("/api/v1/contacto/no-leidos").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").isNumber());
        mockMvc.perform(patch("/api/v1/contacto/" + id).header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leido").value(true));
        mockMvc.perform(delete("/api/v1/contacto/" + id).header("Authorization", admin))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/contacto/" + id).header("Authorization", admin))
                .andExpect(status().isNotFound());
    }
}
