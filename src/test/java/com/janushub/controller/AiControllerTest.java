package com.janushub.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.janushub.service.AiRequestCancelledException;
import com.janushub.service.OpenAiService;

class AiControllerTest {

    private final OpenAiService openAiService = mock(OpenAiService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new AiController(openAiService)).build();

    @Test
    @DisplayName("query: una petición cancelada responde 409 sin respuesta de IA")
    void query_canceladaResponde409() throws Exception {
        when(openAiService.query("hola", "ana", "user", "req-1")).thenThrow(new AiRequestCancelledException());

        mvc.perform(post("/api/ai/query")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"question\":\"hola\",\"username\":\"ana\",\"role\":\"user\",\"requestId\":\"req-1\"}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error").value("cancelled"));
    }

    @Test
    @DisplayName("cancel: indica si la petición estaba en curso")
    void cancel_indicaSiLaPeticionEstabaEnCurso() throws Exception {
        when(openAiService.cancel("req-1")).thenReturn(true);

        mvc.perform(post("/api/ai/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"requestId\":\"req-1\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cancelled").value(true));
    }
}
