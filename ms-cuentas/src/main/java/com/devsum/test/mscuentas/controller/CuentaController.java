package com.devsum.test.mscuentas.controller;

import com.devsum.test.mscuentas.dto.CuentaRequestDTO;
import com.devsum.test.mscuentas.dto.CuentaResponseDTO;
import com.devsum.test.mscuentas.service.CuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @GetMapping
    public ResponseEntity<List<CuentaResponseDTO>> findAll() {
        return ResponseEntity.ok(cuentaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(cuentaService.findById(id));
    }

    @PostMapping
    public ResponseEntity<CuentaResponseDTO> create(@Valid @RequestBody CuentaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody CuentaRequestDTO request) {
        return ResponseEntity.ok(cuentaService.update(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CuentaResponseDTO> partialUpdate(
            @PathVariable Long id,
            @RequestBody CuentaRequestDTO request) {
        return ResponseEntity.ok(cuentaService.partialUpdate(id, request));
    }
}
