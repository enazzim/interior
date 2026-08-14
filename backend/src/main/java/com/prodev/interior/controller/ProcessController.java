package com.prodev.interior.controller;

import com.prodev.interior.dto.ProcessDTO;
import com.prodev.interior.dto.ProcessResponse;
import com.prodev.interior.service.ProcessService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/processes")
@RequiredArgsConstructor
public class ProcessController {

    private final ProcessService processService;

    @GetMapping
    public ResponseEntity<List<ProcessResponse>> getAllProcesses() {
        List<ProcessResponse> processes = processService.getAllProcesses().stream()
                .map(ProcessResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(processes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProcessResponse> getProcessById(@PathVariable Long id) {
        return ResponseEntity.ok(ProcessResponse.from(processService.getProcessById(id)));
    }

    @PostMapping
    public ResponseEntity<ProcessResponse> createProcess(@Valid @RequestBody ProcessDTO dto) {
        return ResponseEntity.ok(ProcessResponse.from(processService.createProcess(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProcessResponse> updateProcess(@PathVariable Long id, @Valid @RequestBody ProcessDTO dto) {
        return ResponseEntity.ok(ProcessResponse.from(processService.updateProcess(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProcess(@PathVariable Long id) {
        processService.deleteProcess(id);
        return ResponseEntity.noContent().build();
    }
}
