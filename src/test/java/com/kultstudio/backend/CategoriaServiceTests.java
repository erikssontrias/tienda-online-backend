package com.kultstudio.backend;

import com.kultstudio.backend.models.Categoria;
import com.kultstudio.backend.repositories.CategoriaRepository;
import com.kultstudio.backend.services.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoriaServiceTests {

    private CategoriaRepository categoriaRepository;
    private CategoriaService categoriaService;

    @BeforeEach
    void preparar() {
        categoriaRepository = mock(CategoriaRepository.class);
        categoriaService = new CategoriaService();
        ReflectionTestUtils.setField(categoriaService, "categoriaRepository", categoriaRepository);
    }

    @Test
    void listaCategorias() {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1);
        categoria.setNombre("Camisetas");
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));

        assertEquals("Camisetas", categoriaService.obtenerCategorias().get(0).getNombre());
    }

    @Test
    void consultaCategoriaPorId() {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1);
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria));

        assertTrue(categoriaService.obtenerCategoriaPorId(1).isPresent());
    }

    @Test
    void guardaCategoria() {
        Categoria categoria = new Categoria();
        when(categoriaRepository.save(categoria)).thenReturn(categoria);

        assertEquals(categoria, categoriaService.guardarCategoria(categoria));
    }

    @Test
    void eliminaCategoriaPorId() {
        categoriaService.eliminarCategoria(1);

        verify(categoriaRepository).deleteById(1);
    }
}
