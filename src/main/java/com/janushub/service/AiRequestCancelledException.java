package com.janushub.service;

public class AiRequestCancelledException extends RuntimeException {

    public AiRequestCancelledException() {
        super("Petición de IA cancelada");
    }
}
