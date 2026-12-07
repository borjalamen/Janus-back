package com.janushub.service;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

// TEMPORAL: benchmark local, se borra al terminar. Solo corre con LLM_BENCH_MODEL definido.
class LlmLatencyBenchmarkTest {

    @Test
    void medirLatenciaModeloLocal() throws Exception {
        String modelPath = System.getenv("LLM_BENCH_MODEL");
        Assumptions.assumeTrue(modelPath != null && !modelPath.isBlank(), "LLM_BENCH_MODEL no definido");

        LocalLlmEngine engine = new LocalLlmEngine();
        ReflectionTestUtils.setField(engine, "provider", "embedded");
        ReflectionTestUtils.setField(engine, "modelPath", modelPath);
        ReflectionTestUtils.setField(engine, "ctxSize", 16384);
        ReflectionTestUtils.setField(engine, "threads", 6);
        ReflectionTestUtils.setField(engine, "gpuLayers", 0);
        engine.loadIfEmbedded();
        try {
            OpenAiService svc = new OpenAiService();
            ReflectionTestUtils.setField(svc, "provider", "embedded");
            ReflectionTestUtils.setField(svc, "fallbackGroq", false);
            ReflectionTestUtils.setField(svc, "localLlmEngine", engine);
            ReflectionTestUtils.setField(svc, "mdPath", "JANUSHUB_GUIA_USUARIO.md");
            ReflectionTestUtils.setField(svc, "maxTokens", 1024);
            svc.init();

            String[][] casos = {
                {"hola", "fsgil@minsait.com", "admin"},
                {"hola", "fsgil@minsait.com", "admin"},
                {"¿Qué es un procedimiento en JanusHub?", "ana@minsait.com", "user"},
                {"Crea una herramienta de prueba llamada BenchTool", "fsgil@minsait.com", "admin"}
            };
            for (String[] c : casos) {
                long t0 = System.nanoTime();
                String estado = "ok";
                int chars = -1;
                try {
                    chars = svc.query(c[0], c[1], c[2]).answer().length();
                } catch (Exception e) {
                    estado = e.getClass().getSimpleName();
                }
                long ms = (System.nanoTime() - t0) / 1_000_000;
                System.out.println("BENCH|" + c[0] + "|" + c[2] + "|ms=" + ms + "|chars=" + chars + "|" + estado);
            }
        } finally {
            engine.close();
        }
    }
}
