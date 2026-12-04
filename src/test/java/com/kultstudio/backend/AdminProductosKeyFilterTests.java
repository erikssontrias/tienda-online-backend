package com.kultstudio.backend;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AdminProductosKeyFilterTests {

    @Test
    void crearSinClaveResponde401YSinContinuarLaPeticion() throws Exception {
        comprobarRechazo("POST", "/api/productos");
    }

    @Test
    void actualizarSinClaveResponde401YSinContinuarLaPeticion() throws Exception {
        comprobarRechazo("PUT", "/api/productos/1");
    }

    @Test
    void eliminarSinClaveResponde401YSinContinuarLaPeticion() throws Exception {
        comprobarRechazo("DELETE", "/api/productos/1");
    }

    private void comprobarRechazo(String metodo, String ruta) throws Exception {
        AdminProductosKeyFilter filtro = new AdminProductosKeyFilter();
        ReflectionTestUtils.setField(filtro, "adminApiKey", "clave-solo-para-pruebas");

        MockHttpServletRequest solicitud = new MockHttpServletRequest(metodo, ruta);
        solicitud.setServletPath(ruta);
        MockHttpServletResponse respuesta = new MockHttpServletResponse();
        AtomicBoolean continua = new AtomicBoolean(false);

        filtro.doFilter(solicitud, respuesta, (request, response) -> continua.set(true));

        assertEquals(401, respuesta.getStatus());
        assertFalse(continua.get(), "La solicitud no debe alcanzar el controlador sin la clave.");
    }
}
