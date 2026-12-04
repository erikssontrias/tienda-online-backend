package com.kultstudio.backend;

import com.kultstudio.backend.controllers.CategoriaController;
import com.kultstudio.backend.services.CategoriaService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoriaController.class)
@Import(CorsConfig.class)
class ValidacionCategoriaTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoriaService categoriaService;

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void rechazaNombreVacioOSoloConEspacios(String nombre) throws Exception {
        String contenido = "{\"nombre\":\"" + nombre + "\",\"descripcion\":\"Prueba QA\"}";

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(contenido))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(categoriaService);
    }
}
