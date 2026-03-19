package com.devsum.test.mscuentas.controller;

import com.devsum.test.mscuentas.dto.MovimientoRequestDTO;
import com.devsum.test.mscuentas.dto.MovimientoResponseDTO;
import com.devsum.test.mscuentas.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService movimientoService;

    @GetMapping
    public ResponseEntity<List<MovimientoResponseDTO>> findAll() {
        return ResponseEntity.ok(movimientoService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(movimientoService.findById(id));
    }

    @PostMapping
    public ResponseEntity<MovimientoResponseDTO> create(@Valid @RequestBody MovimientoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody MovimientoRequestDTO request) {
        return ResponseEntity.ok(movimientoService.update(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MovimientoResponseDTO> partialUpdate(
            @PathVariable Long id,
            @RequestBody MovimientoRequestDTO request) {
        return ResponseEntity.ok(movimientoService.partialUpdate(id, request));
    }
}
