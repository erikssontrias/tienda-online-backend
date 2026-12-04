package com.kultstudio.backend;

import com.kultstudio.backend.dto.ProductoDTO;
import com.kultstudio.backend.models.Categoria;
import com.kultstudio.backend.models.Producto;
import com.kultstudio.backend.repositories.CategoriaRepository;
import com.kultstudio.backend.repositories.ProductoRepository;
import com.kultstudio.backend.services.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductoServiceTests {

    private ProductoRepository productoRepository;
    private CategoriaRepository categoriaRepository;
    private ProductoService productoService;

    @BeforeEach
    void preparar() {
        productoRepository = mock(ProductoRepository.class);
        categoriaRepository = mock(CategoriaRepository.class);
        productoService = new ProductoService();
        ReflectionTestUtils.setField(productoService, "productoRepository", productoRepository);
        ReflectionTestUtils.setField(productoService, "categoriaRepository", categoriaRepository);
    }

    @Test
    void consultaTodosLosProductosConvertidosADto() {
        Producto producto = productoDePrueba();
        when(productoRepository.findAll()).thenReturn(List.of(producto));

        List<ProductoDTO> resultado = productoService.obtenerTodosDTO();

        assertEquals(1, resultado.size());
        assertEquals("QA-001", resultado.get(0).getSku());
        assertEquals("Camisetas", resultado.get(0).getCategoriaNombre());
    }

    @Test
    void consultaPorIdYDevuelveVacioSiNoExiste() {
        when(productoRepository.findById(1)).thenReturn(Optional.of(productoDePrueba()));
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        assertEquals("Producto QA", productoService.obtenerPorIdDTO(1).orElseThrow().getNombre());
        assertTrue(productoService.obtenerPorIdDTO(99).isEmpty());
    }

    @Test
    void consultaProductosDeUnaCategoria() {
        when(productoRepository.findByCategoriaIdCategoria(3)).thenReturn(List.of(productoDePrueba()));

        List<ProductoDTO> resultado = productoService.obtenerPorCategoriaDTO(3);

        assertEquals(1, resultado.size());
        assertEquals(3, resultado.get(0).getIdCategoria());
    }

    @Test
    void obtieneEntidadPorId() {
        when(productoRepository.findById(1)).thenReturn(Optional.of(productoDePrueba()));

        assertTrue(productoService.obtenerEntidadPorId(1).isPresent());
    }

    @Test
    void guardaProductoConLaCategoriaRealDeLaBaseDeDatos() {
        Categoria categoria = categoriaDePrueba();
        Producto recibido = productoDePrueba();
        Producto guardado = productoDePrueba();
        when(categoriaRepository.findById(3)).thenReturn(Optional.of(categoria));
        when(productoRepository.save(recibido)).thenReturn(guardado);

        ProductoDTO resultado = productoService.guardarYConvertir(recibido);

        assertEquals("Camisetas", resultado.getCategoriaNombre());
        assertEquals(categoria, recibido.getCategoria());
        verify(productoRepository).save(recibido);
    }

    @Test
    void noGuardaProductoSiLaCategoriaNoExiste() {
        Producto recibido = productoDePrueba();
        when(categoriaRepository.findById(3)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productoService.guardarYConvertir(recibido));
        verify(productoRepository, never()).save(recibido);
    }

    @Test
    void eliminaProductoPorId() {
        productoService.eliminar(1);

        verify(productoRepository).deleteById(1);
    }

    private Producto productoDePrueba() {
        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("QA-001");
        producto.setNombre("Producto QA");
        producto.setDescripcion("Prueba unitaria");
        producto.setPrecio(new BigDecimal("25000.00"));
        producto.setImagen("https://example.com/qa.jpg");
        producto.setCategoria(categoriaDePrueba());
        return producto;
    }

    private Categoria categoriaDePrueba() {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(3);
        categoria.setNombre("Camisetas");
        return categoria;
    }
}
