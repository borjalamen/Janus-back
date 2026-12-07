package com.janushub.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat(), any()))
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
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat(), any()))
            .thenThrow(new IllegalStateException("modelo no cargado"));

        // Sin apiKey la llamada a Groq falla antes de salir a la red; el mensaje confirma que se intentó.
        assertThatThrownBy(() -> openAiService.query("hola", "ana", "invitado"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageStartingWith("Groq API key no configurada");
    }

    @Test
    @DisplayName("provider embedded sin petición de acción: descarta el bloque ACTION aunque el rol sea admin")
    void embedded_sinPeticionDeAccion_descartaBloqueAction() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "embedded");
        ReflectionTestUtils.setField(openAiService, "fallbackGroq", false);
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat(), any()))
            .thenReturn("Una estimación es un plan de tareas.\n<<<ACTION>>>{\"action\":\"FILL_ESTIMACION\",\"estimationName\":\"x\"}<<<END_ACTION>>>");

        OpenAiService.AiResult result = openAiService.query("Explícame qué es una estimación", "ana", "admin");

        assertThat(result.actionResult()).isNull();
        assertThat(result.answer()).isEqualTo("Una estimación es un plan de tareas.");
    }

    @Test
    @DisplayName("provider embedded con petición de acción: ejecuta el bloque ACTION")
    void embedded_conPeticionDeAccion_ejecutaBloqueAction() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "embedded");
        ReflectionTestUtils.setField(openAiService, "fallbackGroq", false);
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat(), any()))
            .thenReturn("Creo la estimación.\n<<<ACTION>>>{\"action\":\"FILL_ESTIMACION\",\"estimationName\":\"x\"}<<<END_ACTION>>>");

        OpenAiService.AiResult result = openAiService.query("Crea una estimación para PRJ-001", "ana", "user");

        assertThat(result.actionResult()).startsWith("FILL_ESTIMACION_DATA:");
    }

    @Test
    @DisplayName("provider embedded sin petición de acción: el prompt no incluye instrucciones de acciones")
    void embedded_sinPeticionDeAccion_noEnviaInstruccionesDeAccion() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "embedded");
        ReflectionTestUtils.setField(openAiService, "fallbackGroq", false);
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat(), any())).thenReturn("¡Buenas!");

        openAiService.query("hola", "fsgil@minsait.com", "admin");

        ArgumentCaptor<String> system = ArgumentCaptor.forClass(String.class);
        verify(localLlmEngine).chat(system.capture(), anyString(), anyInt(), anyFloat(), any());
        assertThat(system.getValue()).doesNotContain("CAPACIDADES DE AGENTE", "RELLENO DE ESTIMACIÓN");
    }

    @Test
    @DisplayName("provider embedded con petición de acción: el prompt incluye las instrucciones de agente")
    void embedded_conPeticionDeAccion_enviaInstruccionesDeAgente() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "embedded");
        ReflectionTestUtils.setField(openAiService, "fallbackGroq", false);
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat(), any())).thenReturn("Hecho");

        openAiService.query("Crea una estimación para PRJ-001", "ana", "admin");

        ArgumentCaptor<String> system = ArgumentCaptor.forClass(String.class);
        verify(localLlmEngine).chat(system.capture(), anyString(), anyInt(), anyFloat(), any());
        assertThat(system.getValue()).contains("CAPACIDADES DE AGENTE", "RELLENO DE ESTIMACIÓN");
    }

    @Test
    @DisplayName("provider embedded cancelada durante la generación: descarta la respuesta y no ejecuta acciones")
    void embedded_canceladaDuranteGeneracion_noEjecutaAcciones() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "embedded");
        ReflectionTestUtils.setField(openAiService, "fallbackGroq", false);
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat(), any())).thenAnswer(inv -> {
            openAiService.cancel("req-1");
            return "Creo la estimación.\n<<<ACTION>>>{\"action\":\"FILL_ESTIMACION\",\"estimationName\":\"x\"}<<<END_ACTION>>>";
        });

        assertThatThrownBy(() -> openAiService.query("Crea una estimación para PRJ-001", "ana", "admin", "req-1"))
            .isInstanceOf(AiRequestCancelledException.class);
    }

    @Test
    @DisplayName("provider embedded cancelada con respaldo activo: no recurre a Groq")
    void embedded_canceladaConRespaldo_noRecurreAGroq() throws Exception {
        ReflectionTestUtils.setField(openAiService, "provider", "embedded");
        ReflectionTestUtils.setField(openAiService, "fallbackGroq", true);
        when(localLlmEngine.chat(anyString(), anyString(), anyInt(), anyFloat(), any())).thenAnswer(inv -> {
            openAiService.cancel("req-2");
            throw new IllegalStateException("generación interrumpida");
        });

        assertThatThrownBy(() -> openAiService.query("hola", "ana", "invitado", "req-2"))
            .isInstanceOf(AiRequestCancelledException.class);
    }
}
