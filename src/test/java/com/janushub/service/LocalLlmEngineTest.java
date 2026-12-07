package com.janushub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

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

    @Test
    @DisplayName("chat: cancelar a mitad de generación detiene el modelo y la siguiente petición responde")
    void chat_canceladaAMitadDeGeneracion_motorSigueUsable() {
        String modelPath = System.getenv("LLM_LOCAL_MODEL_PATH");
        assumeTrue(modelPath != null && !modelPath.isBlank(), "Requiere LLM_LOCAL_MODEL_PATH con el modelo GGUF");
        LocalLlmEngine engine = new LocalLlmEngine();
        ReflectionTestUtils.setField(engine, "provider", "embedded");
        ReflectionTestUtils.setField(engine, "modelPath", modelPath);
        ReflectionTestUtils.setField(engine, "ctxSize", 4096);
        ReflectionTestUtils.setField(engine, "threads", 4);
        ReflectionTestUtils.setField(engine, "gpuLayers", 0);
        engine.loadIfEmbedded();
        try {
            // El flag se consulta antes de cada token: tras varias consultas ya hay texto generado.
            AtomicInteger checks = new AtomicInteger();
            assertThatThrownBy(() -> engine.chat("Eres un asistente breve.", "Cuenta despacio del 1 al 100, uno por línea.",
                    64, 0.3f, () -> checks.incrementAndGet() > 5))
                .isInstanceOf(AiRequestCancelledException.class);

            assertThat(engine.chat("Eres un asistente breve.", "Di hola.", 16, 0.3f, () -> false)).isNotBlank();
        } finally {
            engine.close();
        }
    }
}
