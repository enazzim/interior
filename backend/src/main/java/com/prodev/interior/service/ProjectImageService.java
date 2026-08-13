package com.prodev.interior.service;

import com.prodev.interior.domain.Project;
import com.prodev.interior.domain.ProjectImage;
import com.prodev.interior.repository.ProjectImageRepository;
import com.prodev.interior.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectImageService {

    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );
    private static final long MAX_FILE_SIZE_BYTES = 100L * 1024 * 1024; // 100MB (application.yml max-file-size와 일치)

    private final ProjectRepository projectRepository;
    private final ProjectImageRepository projectImageRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public List<ProjectImage> uploadImages(Long projectId, List<MultipartFile> files) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("현장을 찾을 수 없습니다: " + projectId));

        List<ProjectImage> savedImages = new ArrayList<>();

        for (MultipartFile file : files) {
            validateImageFile(file);
            try {
                String uuidFileName = fileStorageService.upload(file);
                String imageUrl = fileStorageService.getFileUrl(uuidFileName);

                ProjectImage projectImage = ProjectImage.builder()
                        .project(project)
                        .originalFileName(file.getOriginalFilename())
                        .uuidFileName(uuidFileName)
                        .imageUrl(imageUrl)
                        .build();

                savedImages.add(projectImageRepository.save(projectImage));
            } catch (IOException e) {
                log.error("S3 파일 업로드 중 오류 발생", e);
                throw new RuntimeException("파일 업로드에 실패했습니다.", e);
            }
        }

        return savedImages;
    }

    @Transactional(readOnly = true)
    public List<ProjectImage> getImagesByProjectId(Long projectId) {
        return projectImageRepository.findByProject_ProjectId(projectId);
    }

    @Transactional
    public void deleteImage(Long imageId) {
        ProjectImage projectImage = projectImageRepository.findById(imageId)
                .orElseThrow(() -> new IllegalArgumentException("이미지를 찾을 수 없습니다: " + imageId));

        try {
            fileStorageService.delete(projectImage.getUuidFileName());
        } catch (IOException e) {
            log.error("물리 파일 삭제 실패: {}", projectImage.getUuidFileName(), e);
        }

        projectImageRepository.delete(projectImage);
    }

    private void validateImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("빈 파일은 업로드할 수 없습니다.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("파일 용량은 20MB를 초과할 수 없습니다: " + file.getOriginalFilename());
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("이미지 파일(JPEG, PNG, GIF, WEBP)만 업로드할 수 있습니다: " + file.getOriginalFilename());
        }
    }
}
