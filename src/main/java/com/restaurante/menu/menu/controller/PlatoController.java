package com.restaurante.menu.menu.controller;

import com.restaurante.menu.menu.dto.PlatoCreateDto;
import com.restaurante.menu.menu.dto.PlatoDto;
import com.restaurante.menu.menu.service.PlatoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platos")
public class PlatoController {

    private final PlatoService service;
    public PlatoController(PlatoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PlatoDto>> listar() {
        List<PlatoDto> platos = service.obtenerTodos();
        return ResponseEntity.ok(platos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlatoDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<PlatoDto> crear(@Valid @RequestBody PlatoCreateDto dto) {
        PlatoDto nuevoPlato = service.guardar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPlato);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
