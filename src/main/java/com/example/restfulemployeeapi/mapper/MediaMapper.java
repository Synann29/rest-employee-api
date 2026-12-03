package com.example.restfulemployeeapi.mapper;

import com.example.restfulemployeeapi.domain.Media;
import com.example.restfulemployeeapi.dto.media.CreateMediaRequest;
import com.example.restfulemployeeapi.dto.media.MediaResponse;
import com.example.restfulemployeeapi.dto.media.UpdateMediaRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface MediaMapper {

    MediaResponse toResponse(Media media);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Media fromCreateMediaRequest(CreateMediaRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(@MappingTarget Media media, UpdateMediaRequest request);
}
