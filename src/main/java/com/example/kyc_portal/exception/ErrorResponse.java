package com.example.kyc_portal.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** JSON body returned for every error, e.g. {"status":400,"message":"...","fieldErrors":{...}} */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors) {
}
