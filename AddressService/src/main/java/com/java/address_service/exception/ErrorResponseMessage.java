package com.java.address_service.exception;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ErrorResponseMessage {

    private String message;
    private LocalDateTime timeStamp;
    private String status;

    public ErrorResponseMessage(String message, String status) {
        this.message = message;
        this.status = status;
        this.timeStamp = LocalDateTime.now();
    }


}
