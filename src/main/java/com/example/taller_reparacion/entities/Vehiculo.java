package com.example.taller_reparacion.entities;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vehiculos")

public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String matricula;

    private String modelo;

    private LocalDate fechaMatriculacion;

    @OneToMany(mappedBy = "vehiculo", cascade = CascadeType.REMOVE)
    @JsonIgnoreProperties("vehiculo")
    private List<Averia> averias = new ArrayList<>();

}
