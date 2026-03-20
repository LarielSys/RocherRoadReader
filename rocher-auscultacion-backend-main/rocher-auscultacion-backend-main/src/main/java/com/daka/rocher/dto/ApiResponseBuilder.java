package com.daka.rocher.dto;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ApiResponseBuilder {

    private final MessageSource messageSource;

    public ResponseEntity<Map<String, Object>> buildErrorResponse(
            HttpStatus status,
            String messageKey,
            Object[] messageParams,
            HttpServletRequest request) {

        String localizedMessage = messageSource.getMessage(
                messageKey,
                messageParams,
                getLocale(request)
        );

        return ResponseEntity.status(status).body(Map.of(
                "status", status.value(),
                "message", localizedMessage
        ));
    }

    public String getMessage(String key) {
        return messageSource.getMessage(
                key,
                null,
                Locale.of("es")
        );
    }

    public String getMessage(String key, Object[] args) {
        return messageSource.getMessage(
                key,
                args,
                Locale.of("es")
        );
    }

    private Locale getLocale(HttpServletRequest request) {
        String langHeader = request.getHeader("Accept-Language");
        if (langHeader != null && !langHeader.isEmpty()) {
            // Use forLanguageTag for BCP 47 language tags (e.g., "es", "es-MX")
            return Locale.forLanguageTag(langHeader);
        }
        // Default to Spanish using the new factory method
        return Locale.of("es");
    }
}