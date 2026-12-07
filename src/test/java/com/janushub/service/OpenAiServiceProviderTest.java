package com.janushub.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenAiServiceProviderTest {

    @Mock LocalLlmEngine localLlmEngine;
    @Mock RemoteAiClient remoteAiClient;

    @InjectMocks
    OpenAiService openAiService;

    @Test
    @DisplayName("provider remote: devuelve el resultado remoto sin usar el modelo local")
    void remote_devuelveResultadoRemoto() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "remote");
        when(remoteAiClient.query("crea una herramienta", "ana", "admin"))
            .thenReturn(new OpenAiService.AiResult("Hecho", "✅ Herramienta creada"));

        OpenAiService.AiResult result = openAiService.query("crea una herramienta", "ana", "admin");

        assertThat(result.answer()).isEqualTo("Hecho");
        assertThat(result.actionResult()).isEqualTo("✅ Herramienta creada");
        verifyNoInteractions(localLlmEngine);
    }

    @Test
    @DisplayName("provider embedded sin respaldo: propaga el error del modelo local")
    void embedded_sinRespaldo_propagaError() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "embedded");
        ReflectionTestUtils.setField(openAiService, "fallbackGroq", false);
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat()))
            .thenThrow(new IllegalStateException("modelo no cargado"));

        assertThatThrownBy(() -> openAiService.query("hola", "ana", "invitado"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("modelo no cargado");
    }

    @Test
    @DisplayName("provider embedded con respaldo: si el modelo local falla se intenta Groq")
    void embedded_conRespaldo_recurreAGroq() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "embedded");
        ReflectionTestUtils.setField(openAiService, "fallbackGroq", true);
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat()))
            .thenThrow(new IllegalStateException("modelo no cargado"));

        // Sin apiKey la llamada a Groq falla antes de salir a la red; el mensaje confirma que se intentó.
        assertThatThrownBy(() -> openAiService.query("hola", "ana", "invitado"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageStartingWith("Groq API key no configurada");
    }
}
