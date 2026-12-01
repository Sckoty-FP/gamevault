package com.eliasb.gamevault.demo.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity                    //Identifica que es una tabla con base de datos
@Table(name = "estudio")   //Nombre de la tabla
@Getter
@Setter
public class Estudio {

    @Id                                                       //Identifica que sera el ID
    @GeneratedValue(strategy = GenerationType.IDENTITY)      //Como se genera el ID
    private Long id;

    private String nombre;
    private String pais;


    @OneToMany(mappedBy = "estudio",    // ← debe coincidir exactamente que en la clase hijo. %%%
            cascade = CascadeType.ALL, orphanRemoval = true)       // cascade ALL: guardar, actualizar o borrar el estudio se aplica también a sus videojuegos
    private List<Videojuego> videojuegos = new ArrayList<>();                               // orphanRemoval: al quitar un videojuego de esta lista, se borra de la BD.
}
