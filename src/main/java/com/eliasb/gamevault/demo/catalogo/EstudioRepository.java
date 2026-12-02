package com.eliasb.gamevault.demo.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EstudioRepository extends JpaRepository<Estudio, Long> {    // [2.1] CRUD ya hecho
    
    @Query("SELECT e FROM Estudio e JOIN e.videojuegos v GROUP BY e ORDER BY COUNT(v) DESC, e.nombre ASC")    // [2.3] JPQL: ranking por nº de juegos
    List<Estudio> rankingPorNumeroDeVideojuegos();
    @Query(value = """
        SELECT e.*, ROW_NUMBER() OVER (ORDER BY COUNT(v.id) DESC, e.nombre ASC) AS posicion,
               COUNT(v.id) AS total
        FROM estudio e LEFT JOIN videojuego v ON v.estudio_id = e.id
        GROUP BY e.id
        ORDER BY posicion
        """,
            nativeQuery = true)           // [2.5] nativa: ROW_NUMBER solo existe en SQL
    List<Object[]> rankingConPosicion();
}
