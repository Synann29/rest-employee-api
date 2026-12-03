package com.example.restfulemployeeapi.sevice.impl;

import com.example.restfulemployeeapi.domain.Media;
import com.example.restfulemployeeapi.dto.media.CreateMediaRequest;
import com.example.restfulemployeeapi.dto.media.MediaResponse;
import com.example.restfulemployeeapi.dto.media.UpdateMediaRequest;
import com.example.restfulemployeeapi.mapper.MediaMapper;
import com.example.restfulemployeeapi.repository.MediaRepository;
import com.example.restfulemployeeapi.sevice.MediaService;
import com.example.restfulemployeeapi.utils.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {

    private final MediaRepository mediaRepository;
    private final MediaMapper mediaMapper;

    @Value("${media.location}")
    private String mediaLocation;

    @Value("${media.client-url}")
    private String clientUrl;

    @Value("${media.base-url}")
    private String baseUrl;

    // image/jpeg, image/png,..
    private static final Set<String> ALLOWED_TYPES =
            Set.of("image/jpeg", "image/png");

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MediaResponse> getAllWithPage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 0 or greater and size must be between 1 and 100."
            );
        }

        Page<Media> mediaPage = mediaRepository.findAll(PageRequest.of(page, size));
        return PageResponse.<MediaResponse>builder()
                .content(mediaPage.getContent().stream().map(mediaMapper::toResponse).toList())
                .pageNumber((long) mediaPage.getNumber())
                .size((long) mediaPage.getSize())
                .totalElements(mediaPage.getTotalElements())
                .totalPages((long) mediaPage.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MediaResponse getMediaById(Long id) {
        return mediaMapper.toResponse(getById(id));
    }

    @Override
    @Transactional
    public MediaResponse createMedia(CreateMediaRequest request) {
        Media media = mediaMapper.fromCreateMediaRequest(request);
        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    @Override
    @Transactional
    public MediaResponse updateMedia(Long id, UpdateMediaRequest request) {
        Media media = getById(id);
        mediaMapper.updateEntity(media, request);
        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    @Override
    @Transactional
    public void deleteMediaById(Long id) {
        mediaRepository.delete(getById(id));
    }

    @Override
    @Transactional
    public MediaResponse uploadSingle(MultipartFile file) {
        try {
            if (!ALLOWED_TYPES.contains(file.getContentType())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Accept only JPEG or PNG"
                );
            }

            // 1. Extract extension
            String extension = StringUtils.getFilenameExtension(
                    file.getOriginalFilename()
            );

            // 2. Generate new name
            String newName = UUID.randomUUID() + "."  + extension;

            // 3. Copy to media location
            Path uploadPath = Path.of(mediaLocation)
                    .toAbsolutePath()
                    .normalize();

            Path target = uploadPath.resolve(newName);

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            Media media = new Media();
            media.setFileName(newName);
            media.setSize(Files.size(target));
            media.setContentType(Files.probeContentType(target));
            media.setUrl(baseUrl + clientUrl + "/" + newName);
            return mediaMapper.toResponse(media);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to upload media"
            );
        }

    }
    @Override
    @Transactional(readOnly = true)
    public MediaResponse getMediaByName(String name) {
        Media media = mediaRepository.findByFileName(name)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media has not been found."
                ));
        return mediaMapper.toResponse(media);
    }

    // check whether id exist?
    private Media getById(Long id) {
        return mediaRepository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Media has not been found."
                ));
    }

}
