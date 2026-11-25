package com.example.restfulemployeeapi.utils;

import lombok.Builder;

import java.util.List;

@Builder    // to build object PageResponse
public record PageResponse <T> (    // use generic type to allow retrieve all type
        List<T> content,

        Long pageNumber,

        Long size,

        Long totalElements,

        Long totalPages

) {
}
