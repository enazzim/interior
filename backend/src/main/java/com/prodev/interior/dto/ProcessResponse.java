package com.prodev.interior.dto;

import com.prodev.interior.domain.Process;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProcessResponse {
    private Long processId;
    private String processName;
    private Integer sortOrder;

    public static ProcessResponse from(Process process) {
        return ProcessResponse.builder()
                .processId(process.getProcessId())
                .processName(process.getProcessName())
                .sortOrder(process.getSortOrder())
                .build();
    }
}
