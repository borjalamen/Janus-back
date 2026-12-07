package com.janushub.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LocalLlmEngineTest {

    @Test
    @DisplayName("ensureFits: rechaza un prompt que no deja hueco para la respuesta")
    void ensureFits_rechazaPromptSinHuecoParaRespuesta() {
        assertThatThrownBy(() -> LocalLlmEngine.ensureFits(15361, 16384, 1024))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("15361 tokens");
    }

    @Test
    @DisplayName("ensureFits: acepta un prompt que ocupa exactamente el presupuesto")
    void ensureFits_aceptaPromptJustoEnPresupuesto() {
        assertThatCode(() -> LocalLlmEngine.ensureFits(15360, 16384, 1024)).doesNotThrowAnyException();
    }
}
