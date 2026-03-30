package com.taskmanager.api.domain;

// Extender RuntimeException significa que o Java não vai nos obrigar a colocar "throws" em todo lugar
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}