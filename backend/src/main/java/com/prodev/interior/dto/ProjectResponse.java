package com.prodev.interior.dto;

import com.prodev.interior.domain.Project;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ProjectResponse {
    private Long projectId;
    private String projectName;
    private String address;
    private String status;
    private LocalDateTime createdAt;
    private Long clientVendorId;
    private String clientVendorName;

    public static ProjectResponse from(Project project) {
        return ProjectResponse.builder()
                .projectId(project.getProjectId())
                .projectName(project.getProjectName())
                .address(project.getAddress())
                .status(project.getStatus())
                .createdAt(project.getCreatedAt())
                .clientVendorId(project.getClientVendorId())
                .clientVendorName(project.getClientVendorName())
                .build();
    }
}
