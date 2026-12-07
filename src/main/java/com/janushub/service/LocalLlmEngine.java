package com.janushub.service;

import java.util.List;
import java.util.function.BooleanSupplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import de.kherud.llama.InferenceParameters;
import de.kherud.llama.LlamaIterator;
import de.kherud.llama.LlamaModel;
import de.kherud.llama.ModelParameters;
import de.kherud.llama.Pair;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
public class LocalLlmEngine {

    private static final Logger log = LoggerFactory.getLogger(LocalLlmEngine.class);

    @Value("${llm.provider:groq}")
    private String provider;

    @Value("${llm.local.model-path:}")
    private String modelPath;

    @Value("${llm.local.ctx-size:8192}")
    private int ctxSize;

    @Value("${llm.local.threads:4}")
    private int threads;

    @Value("${llm.local.gpu-layers:0}")
    private int gpuLayers;

    private LlamaModel model;

    @PostConstruct
    void loadIfEmbedded() {
        if (!"embedded".equalsIgnoreCase(provider)) {
            return;
        }
        try {
            model = new LlamaModel(new ModelParameters()
                .setModel(modelPath)
                .setCtxSize(ctxSize)
                .setThreads(threads)
                .setGpuLayers(gpuLayers));
            log.info("Modelo local cargado desde {}", modelPath);
        } catch (Exception | LinkageError e) {
            log.error("No se pudo cargar el modelo local '{}': {}", modelPath, e.toString());
        }
    }

    /**
     * Genera la respuesta aplicando la plantilla de chat del propio modelo.
     * Se serializa porque un mismo contexto de llama.cpp no admite inferencias concurrentes.
     * Si {@code cancelled} pasa a true, la generación se detiene y se lanza AiRequestCancelledException.
     */
    public synchronized String chat(String systemPrompt, String userContent, int maxTokens, float temperature,
                                    BooleanSupplier cancelled) {
        if (model == null) {
            throw new IllegalStateException("Modelo local no disponible (revisa llm.local.model-path)");
        }
        if (cancelled.getAsBoolean()) {
            throw new AiRequestCancelledException();
        }
        String prompt = model.applyTemplate(new InferenceParameters("")
            .setMessages(systemPrompt, List.of(new Pair<>("user", userContent))));
        ensureFits(model.encode(prompt).length, ctxSize, maxTokens);
        StringBuilder answer = new StringBuilder();
        LlamaIterator tokens = model.generate(new InferenceParameters(prompt)
            .setNPredict(maxTokens)
            .setTemperature(temperature)).iterator();
        while (tokens.hasNext()) {
            if (cancelled.getAsBoolean()) {
                // Cancelar desde otro hilo mientras next() espera deja ese hilo bloqueado en llama.cpp.
                tokens.cancel();
                throw new AiRequestCancelledException();
            }
            answer.append(tokens.next().text);
        }
        return answer.toString();
    }

    /**
     * llama.cpp no falla si el prompt supera el contexto: descarta en silencio el inicio
     * (incluido el prompt de sistema), así que la comprobación se hace antes de inferir.
     */
    static void ensureFits(int promptTokens, int ctxSize, int maxTokens) {
        if (promptTokens + maxTokens > ctxSize) {
            throw new IllegalArgumentException("La consulta ocupa " + promptTokens
                + " tokens y el modelo local admite " + (ctxSize - maxTokens)
                + " de entrada. Reduce la pregunta o el adjunto.");
        }
    }

    @PreDestroy
    void close() {
        if (model != null) {
            model.close();
        }
    }
}
