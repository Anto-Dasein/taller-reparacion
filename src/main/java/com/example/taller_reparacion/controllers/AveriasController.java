package com.example.taller_reparacion.controllers;

import com.example.taller_reparacion.entities.Averia;
import com.example.taller_reparacion.entities.EstadoReparacion;
import com.example.taller_reparacion.entities.Vehiculo;
import com.example.taller_reparacion.repositories.AveriaRepository;
import com.example.taller_reparacion.repositories.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/averias")
public class AveriasController {

    @Autowired
    private AveriaRepository averiaRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    // GET /api/averias -> 200 OK

    @GetMapping
    public ResponseEntity<List<Averia>> findAllAverias() {
        return ResponseEntity.ok(averiaRepository.findAll());
    }

    // GET /api/averias/{id} -> 200 OK | 404 Not Found

    @GetMapping("/{id}")
    public ResponseEntity<Averia> findAveria(@PathVariable Long id) {
        return averiaRepository.findById(id)
                .map(averia -> ResponseEntity.ok(averia))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /api/averias -> 201 Created | 400 Bad Request | 404 Not Found

    @PostMapping
    @Transactional
    public ResponseEntity<Averia> createAveria(@RequestBody Averia averia) {

        // 1. Si no se indica ningun vehiculo (o viene sin id) -> 400 Bad Request

        if (averia.getVehiculo() == null || averia.getVehiculo().getId() == null) {
            return ResponseEntity.badRequest().build();
        }

        // 2. Buscar el vehiculo en BD; si no existe -> 404 Not Found

        Optional<Vehiculo> vehiculoOpt = vehiculoRepository.findById(averia.getVehiculo().getId());
        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Vehiculo vehiculo = vehiculoOpt.get();
        averia.setId(null);

        // 3. Si no se indica estado, asignar PENDIENTE por defecto
        if (averia.getEstado() == null) {
            averia.setEstado(EstadoReparacion.PENDIENTE);
        }

        // 4. Sincronizacion de la relacion bidireccional

        averia.setVehiculo(vehiculo);
        Averia averiaGuardada = averiaRepository.saveAndFlush(averia);
        vehiculo.getAverias().add(averiaGuardada);

        return ResponseEntity.status(HttpStatus.CREATED).body(averiaGuardada);
    }

    // PUT /api/averias/{id} -> 200 OK | 404 Not Found
    // Solo se pueden modificar descripcion y estado
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Averia> updateAveria(@PathVariable Long id, @RequestBody Averia averiaNueva) {
        Optional<Averia> averiaOpt = averiaRepository.findById(id);
        if (averiaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Averia averia = averiaOpt.get();
        averia.setDescripcion(averiaNueva.getDescripcion());
        if (averiaNueva.getEstado() != null) {
            averia.setEstado(averiaNueva.getEstado());
        }

        Averia averiaActualizada = averiaRepository.saveAndFlush(averia);
        return ResponseEntity.ok(averiaActualizada);
    }

    // DELETE /api/averias/{id} -> 204 No Content | 404 Not Found
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteAveria(@PathVariable Long id) {
        Optional<Averia> averiaOpt = averiaRepository.findById(id);
        if (averiaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Averia averia = averiaOpt.get();
        // Sincronizacion de la relacion bidireccional: quitar la averia de la lista del vehiculo
        Vehiculo vehiculo = averia.getVehiculo();
        if (vehiculo != null) {
            vehiculo.getAverias().remove(averia);
        }

        averiaRepository.delete(averia);
        return ResponseEntity.noContent().build();
    }
}