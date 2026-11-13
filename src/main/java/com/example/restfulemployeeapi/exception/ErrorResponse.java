package com.example.restfulemployeeapi.exception;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record ErrorResponse<T>(

        // response overall

        Boolean status,

        Integer code,

        String message,

        List<FieldErrorResponse> errors,

        LocalDateTime timestamp

) {
}

