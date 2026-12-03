package com.example.restfulemployeeapi.repository;

import com.example.restfulemployeeapi.domain.Media;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MediaRepository extends JpaRepository<Media, Long> {

    Optional<Media> findByFileName(String fileName);
}
