package com.mairui.exception;

public class MairuiHttpException extends MairuiApiException {
    private final Integer statusCode;
    private final Object payload;

    public MairuiHttpException(String message) {
        this(message, null, null);
    }

    public MairuiHttpException(String message, Integer statusCode, Object payload) {
        super(message);
        this.statusCode = statusCode;
        this.payload = payload;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public Object getPayload() {
        return payload;
    }
}
