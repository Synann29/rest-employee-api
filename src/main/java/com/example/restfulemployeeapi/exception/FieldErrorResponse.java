package com.example.restfulemployeeapi.exception;

import lombok.Builder;

@Builder
public record FieldErrorResponse(

    String field,

    String message

) {
}
