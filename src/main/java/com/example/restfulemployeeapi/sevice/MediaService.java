package com.example.restfulemployeeapi.sevice;


import com.example.restfulemployeeapi.dto.media.CreateMediaRequest;
import com.example.restfulemployeeapi.dto.media.MediaResponse;
import com.example.restfulemployeeapi.dto.media.UpdateMediaRequest;
import com.example.restfulemployeeapi.utils.PageResponse;
import org.springframework.web.multipart.MultipartFile;

public interface MediaService {

    PageResponse<MediaResponse> getAllWithPage(int page, int size);

    MediaResponse getMediaById(Long id);

    MediaResponse createMedia(CreateMediaRequest request);

    MediaResponse updateMedia(Long id, UpdateMediaRequest request);

    void deleteMediaById(Long id);

    MediaResponse uploadSingle(
            MultipartFile file
    );

    MediaResponse getMediaByName(
            String name
    );

}