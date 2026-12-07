package com.janushub.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class OpenAiServiceDocsTest {

    @Test
    @DisplayName("init: indexa la guía de usuario desde el classpath")
    void init_indexaGuiaDesdeClasspath() {
        OpenAiService openAiService = new OpenAiService();
        ReflectionTestUtils.setField(openAiService, "mdPath", "JANUSHUB_GUIA_USUARIO.md");

        openAiService.init();

        Map<?, ?> sections = (Map<?, ?>) ReflectionTestUtils.getField(openAiService, "sections");
        assertThat(sections).hasSizeGreaterThan(10);
    }

    @Test
    @DisplayName("contexto local: un saludo no arrastra secciones de la guía")
    void contextoLocal_saludoSinCoincidencias_vacio() {
        OpenAiService openAiService = cargarGuia();

        String contexto = ReflectionTestUtils.invokeMethod(openAiService, "findRelevantContext", "hola", 2, 1200, false);

        assertThat(contexto).isEmpty();
    }

    @Test
    @DisplayName("contexto local: nunca supera el presupuesto de caracteres")
    void contextoLocal_respetaPresupuestoDeCaracteres() {
        OpenAiService openAiService = cargarGuia();

        String contexto = ReflectionTestUtils.invokeMethod(openAiService, "findRelevantContext", "¿qué es JanusHub?", 2, 1200, false);

        assertThat(contexto).isNotBlank();
        assertThat(contexto.length()).isLessThanOrEqualTo(1200);
    }

    private OpenAiService cargarGuia() {
        OpenAiService openAiService = new OpenAiService();
        ReflectionTestUtils.setField(openAiService, "mdPath", "JANUSHUB_GUIA_USUARIO.md");
        openAiService.init();
        return openAiService;
    }
}
