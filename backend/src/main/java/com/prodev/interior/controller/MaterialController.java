package com.prodev.interior.controller;

import com.prodev.interior.dto.MaterialCreateRequest;
import com.prodev.interior.dto.MaterialResponse;
import com.prodev.interior.dto.MaterialUpdateRequest;
import com.prodev.interior.service.MaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping
    public ResponseEntity<List<MaterialResponse>> getAllMaterials() {
        List<MaterialResponse> materials = materialService.getAllMaterials().stream()
                .map(MaterialResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(materials);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaterialResponse> getMaterialById(@PathVariable Long id) {
        return ResponseEntity.ok(MaterialResponse.from(materialService.getMaterialById(id)));
    }

    @PostMapping
    public ResponseEntity<MaterialResponse> createMaterial(@Valid @RequestBody MaterialCreateRequest request) {
        return ResponseEntity.ok(MaterialResponse.from(materialService.createMaterial(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaterialResponse> updateMaterial(@PathVariable Long id, @Valid @RequestBody MaterialUpdateRequest request) {
        return ResponseEntity.ok(MaterialResponse.from(materialService.updateMaterial(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return ResponseEntity.noContent().build();
    }
}
