package com.prodev.interior.controller;

import com.prodev.interior.dto.CompanyDTO;
import com.prodev.interior.dto.CompanyResponse;
import com.prodev.interior.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> getCompanyById(@PathVariable Long id) {
        return ResponseEntity.ok(CompanyResponse.from(companyService.getCompanyById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompanyResponse> updateCompany(@PathVariable Long id, @Valid @RequestBody CompanyDTO dto) {
        return ResponseEntity.ok(CompanyResponse.from(companyService.updateCompany(id, dto)));
    }
}
