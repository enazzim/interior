package com.prodev.interior.dto;

import com.prodev.interior.domain.ProjectImage;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProjectImageResponse {
    private Long imageId;
    private String imageUrl;
    private String originalFileName;

    public static ProjectImageResponse from(ProjectImage image) {
        return ProjectImageResponse.builder()
                .imageId(image.getImageId())
                .imageUrl(image.getImageUrl())
                .originalFileName(image.getOriginalFileName())
                .build();
    }
}
