package com.admitflow.Exception;

import java.util.Map;

import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class WebSocketExceptionHandler {

    @MessageExceptionHandler(WebSocError.class)
    @SendToUser("/queue/errors")
    public Map<String, String> handleWebSocError(WebSocError ex) {
        return Map.of(
            "error", "WEBSOCKET_ERROR",
            "message", ex.getMessage()
        );
    }
}