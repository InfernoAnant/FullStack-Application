package com.admitflow.Exception;

public class WebSocError extends Exception {
    public WebSocError(String message) {
        super(message);
    }
    public WebSocError(){
        super("WebSocket Error");
    }
}
