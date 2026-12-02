package com.eliasb.gamevault.demo.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity                     // [1.1] Identifica que es una tabla con base de datos
@Table(name = "estudio")    // [1.1] nombre de la tabla
@Getter                     // [1.2] Importante escribir Getter y Setter el lombok los crea automatico.
@Setter
public class Estudio {

    @Id                                                       // [1.3] Identifica que sera el ID
    @GeneratedValue(strategy = GenerationType.IDENTITY)      // [1.3] Como se genera el ID, el Identity genera el ID autoincremental la base de datos.
    private Long id;                        // [1.4] columnas
    private String nombre;
    private String pais;


    @OneToMany(mappedBy = "estudio",    // mappedBy = "estudio": el dueño de la relación es el campo estudio de Videojuego. La FK (estudio_id) está en la tabla videojuego, no en esta."
            cascade = CascadeType.ALL, orphanRemoval = true)       // [1.6] borrar estudio borra sus juegos
    private List<Videojuego> videojuegos = new ArrayList<>();                               // orphanRemoval: al quitar un videojuego de esta lista, se borra de la BD.
}   // [1.6] lista vacía, asi no da nunca null
