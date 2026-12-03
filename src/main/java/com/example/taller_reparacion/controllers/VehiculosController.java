package com.example.taller_reparacion.controllers;


import com.example.taller_reparacion.entities.Averia;
import com.example.taller_reparacion.entities.EstadoReparacion;
import com.example.taller_reparacion.entities.Vehiculo;
import com.example.taller_reparacion.repositories.VehiculoRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculosController {

    @Autowired
    private VehiculoRepository vehiculoRepository;

    // GET /api/vehiculos -> 200 Ok

    @GetMapping
    public ResponseEntity<List<Vehiculo>> findAllVehiculos() {
        return ResponseEntity.ok(vehiculoRepository.findAll());

    }

    // GET /api/vehiculos/{id} --> 200 OK | 404 Not Found

    @GetMapping("/{id}")
    public ResponseEntity<Vehiculo> findVehiculo(@PathVariable Long id) {
        return vehiculoRepository.findById(id)
                .map(vehiculo -> ResponseEntity.ok(vehiculo))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /api/vehiculos -> 201 Created
    @PostMapping

    public ResponseEntity<Vehiculo>
    createVehiculo(@RequestBody Vehiculo vehiculo){
        vehiculo.setId(null);
        if (vehiculo.getAverias() == null){
            vehiculo.setAverias(new ArrayList<>());
        }
        Vehiculo vehiculoGuardado = vehiculoRepository.save(vehiculo);
        return  ResponseEntity.status(HttpStatus.CREATED).body(vehiculoGuardado);
    }

    // PUT /api/vehiculos/{id} -> 200 OK | 404 not found

    @PutMapping("/{id}")
    public ResponseEntity<Vehiculo> updateVehiculo(@PathVariable Long id, @RequestBody Vehiculo vehiculoNuevo) {
        return vehiculoRepository.findById(id)
                .map(vehiculo -> {
                    vehiculo.setMatricula(vehiculoNuevo.getMatricula());

                    vehiculo.setModelo(vehiculoNuevo.getModelo());

                    vehiculo.setFechaMatriculacion(vehiculoNuevo.getFechaMatriculacion());

                    return ResponseEntity.ok(vehiculoRepository.save(vehiculo));

                }).orElseGet(() -> ResponseEntity.notFound().build());
    }
    // DELETE /api/vehiculos/{id} -> 204 No Content | 404 Not Found | 409 Conflict

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteVehiculo(@PathVariable Long id) {
        Optional<Vehiculo> vehiculoOpt = vehiculoRepository.findById(id);
        if (vehiculoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Vehiculo vehiculo = vehiculoOpt.get();
        boolean tieneAveriasSinTerminar = vehiculo.getAverias().stream()
                .anyMatch(averia -> averia.getEstado() == EstadoReparacion.PENDIENTE
                        || averia.getEstado() == EstadoReparacion.EN_REPARACION);
        if (tieneAveriasSinTerminar) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        // Gracias a CascadeType.REMOVE, al borrar el vehiculo se eliminan tambien sus averias TERMINADO
        vehiculoRepository.delete(vehiculo);
        return ResponseEntity.noContent().build();
    }
    // GET /api/vehiculos/{id}/averias -> 200 OK | 404 Not Found

    @GetMapping("/{id}/averias")
    @Transactional(readOnly = true)
    public ResponseEntity<List<Averia>> findAveriasByVehiculo(@PathVariable Long id) {
        return vehiculoRepository.findById(id)
                .map(vehiculo -> ResponseEntity.ok(vehiculo.getAverias()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}


