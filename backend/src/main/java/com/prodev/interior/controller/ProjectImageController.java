package com.prodev.interior.controller;

import com.prodev.interior.dto.ProjectImageResponse;
import com.prodev.interior.service.ProjectImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects/{projectId}/images")
@RequiredArgsConstructor
public class ProjectImageController {

    private final ProjectImageService projectImageService;

    @PostMapping
    public ResponseEntity<?> uploadImages(
            @PathVariable Long projectId,
            @RequestParam("files") List<MultipartFile> files) {
        try {
            List<ProjectImageResponse> uploadedImages = projectImageService.uploadImages(projectId, files).stream()
                    .map(ProjectImageResponse::from)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(uploadedImages);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<ProjectImageResponse>> getImages(@PathVariable Long projectId) {
        List<ProjectImageResponse> images = projectImageService.getImagesByProjectId(projectId).stream()
                .map(ProjectImageResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(images);
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<?> deleteImage(
            @PathVariable Long projectId,
            @PathVariable Long imageId) {
        projectImageService.deleteImage(imageId);
        return ResponseEntity.ok().build();
    }
}
