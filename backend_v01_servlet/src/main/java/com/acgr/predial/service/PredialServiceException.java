package com.acgr.predial.service;

public class PredialServiceException extends Exception {

    public enum Type {
        NOT_FOUND,
        DATABASE_NOT_CONFIGURED,
        DATABASE_ERROR
    }

    private final Type type;

    public PredialServiceException(Type type, String message) {
        super(message);
        this.type = type;
    }

    public PredialServiceException(Type type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }

    public Type getType() {
        return type;
    }
}
