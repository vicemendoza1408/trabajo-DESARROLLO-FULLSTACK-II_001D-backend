package cl.fuma.tienda.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

// Comprueba que Swagger documente todos los grupos de endpoints y guarda la especificación OpenAPI
// en target/openapi.json (es la "Documentación de APIs" que se entrega en docs/openapi.json).
class DocumentacionApiTest extends BaseApiTest {

    @Test
    void swaggerDocumentaTodosLosEndpoints() throws Exception {
        String especificacion = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/auth/login']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/auth/registro']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/productos/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/productos/stock-critico']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/usuarios/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/boletas/mias']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/contacto']").exists())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        Files.writeString(Path.of("target", "openapi.json"), especificacion, StandardCharsets.UTF_8);
    }

    @Test
    void laInterfazDeSwaggerEsPublica() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
