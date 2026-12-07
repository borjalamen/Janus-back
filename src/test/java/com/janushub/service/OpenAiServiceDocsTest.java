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
}
