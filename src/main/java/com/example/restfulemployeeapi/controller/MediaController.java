package com.example.restfulemployeeapi.controller;

import com.example.restfulemployeeapi.dto.media.CreateMediaRequest;
import com.example.restfulemployeeapi.dto.media.MediaResponse;
import com.example.restfulemployeeapi.dto.media.UpdateMediaRequest;
import com.example.restfulemployeeapi.sevice.MediaService;
import com.example.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/medias")
public class MediaController {

    private final MediaService mediaService;

    @GetMapping
    public PageResponse<MediaResponse> getAllMedia(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return mediaService.getAllWithPage(page, size);
    }

    @GetMapping("/{id}")
    public MediaResponse getMediaById(
            @PathVariable Long id) {
        return mediaService.getMediaById(id);
    }

    @GetMapping("/{name}")
    public MediaResponse getMediaByName(
            @PathVariable String name) {
        return mediaService.getMediaByName(name);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse uploadSingleMedia(
            @RequestPart("file")MultipartFile file
    ) {
        return mediaService.uploadSingle(file);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse createMedia(
            @Valid @RequestBody CreateMediaRequest request
    ) {
        return mediaService.createMedia(request);
    }

    @PutMapping("/{id}")
    public MediaResponse updateMedia(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMediaRequest request
    ) {
        return mediaService.updateMedia(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMedia(@PathVariable Long id) {
        mediaService.deleteMediaById(id);
    }
}