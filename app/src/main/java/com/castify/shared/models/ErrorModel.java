package com.castify.shared.models;

public class ErrorModel {
    private final String errorCode;
    private final int errorMsg;

    public ErrorModel(String errorCode, int errorMsg ){
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public int getErrorMsg() {
        return errorMsg;
    }
}
