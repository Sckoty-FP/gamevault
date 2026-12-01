package com.eliasb.gamevault.demo.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Entity                       //Identifica que es una tabla con base de datos
@Table(name = "videojuego")   //Nombre de la tabla
@Getter
@Setter
public class Videojuego {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String titulo;
    private BigDecimal precio;
    private LocalDate fechaLanzamiento;

    // En Videojuego (el lado "muchos")
    // Indica el tipo de relacion  //LAZY: al cargar un video juego no se carga su estudio hasta que se llame
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudio_id")                      // Inserta el ID(FK) que integra la tabla Principal
    private Estudio estudio;            // ← este nombre %%%
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")               //DEFINE EL TIPO DE COLUMNA JSONB
    private Map<String, Object> detallesPlataforma;
}
