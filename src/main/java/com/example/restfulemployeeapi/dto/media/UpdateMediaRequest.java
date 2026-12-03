package com.example.restfulemployeeapi.dto.media;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateMediaRequest(

        @NotBlank(message = "File name is required")
        String fileName,

        @NotBlank(message = "Content type is required")
        String contentType,

        @NotNull(message = "Size is required")
        @PositiveOrZero(message = "Size must be zero or greater")
        Long size,

        @NotBlank(message = "URL is required")
        String url

) {
}
