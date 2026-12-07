package com.janushub.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import de.kherud.llama.InferenceParameters;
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
     */
    public synchronized String chat(String systemPrompt, String userContent, int maxTokens, float temperature) {
        if (model == null) {
            throw new IllegalStateException("Modelo local no disponible (revisa llm.local.model-path)");
        }
        String prompt = model.applyTemplate(new InferenceParameters("")
            .setMessages(systemPrompt, List.of(new Pair<>("user", userContent))));
        return model.complete(new InferenceParameters(prompt)
            .setNPredict(maxTokens)
            .setTemperature(temperature));
    }

    @PreDestroy
    void close() {
        if (model != null) {
            model.close();
        }
    }
}
