package com.eliasb.gamevault.demo.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Entity                          // [1.1] es una tabla de la BD       //Identifica que es una tabla con base de datos
@Table(name = "videojuego")     // [1.1] nombre de la tabla
@Getter                         // [1.2] Importante escribir Getter y Setter el lombok los crea automatico.
@Setter                         // [1.2] Importante escribir Getter y Setter el lombok los crea automatico.
public class Videojuego {

    @Id                                                       // [1.3] clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY)       // [1.3]Como se genera el ID, el Identity genera el ID autoincremental la base de datos.
    private Long id;                    
    private String titulo;                     // [1.4] columnas
    private BigDecimal precio;
    private LocalDate fechaLanzamiento;

    // En Videojuego (el lado "muchos")
    // Indica el tipo de relacion  //LAZY: al cargar un video juego no se carga su estudio hasta que se llame
    
    @ManyToOne(fetch = FetchType.LAZY)       // [1.5] lado muchos: el estudio se carga al pedirlo
    @JoinColumn(name = "estudio_id")         // [1.5]  Inserta el ID(FK) que integra la tabla Principal.
    private Estudio estudio;                 // [1.5] mismo nombre que el mappedBy de Estudio  %%%
    @JdbcTypeCode(SqlTypes.JSON)             // [1.7] convierte el Map de Java a JSON y al revés.
    @Column(columnDefinition = "jsonb")      // [1.7]DEFINE EL TIPO DE COLUMNA JSONB


    private Map<String, Object> detallesPlataforma;
}
