package com.eliasb.gamevault.demo.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


public interface VideojuegoRepository extends
        JpaRepository<Videojuego, Long>,                   // [2.1] CRUD ya hecho
        JpaSpecificationExecutor<Videojuego> {             // [2.2] permite filtros dinámicos
                                                            //JpaSpecificationExecutor: solo si vas a usar findAll(spec, pageable) con Specifications
    @Query("SELECT v FROM Videojuego v WHERE v.estudio.nombre = :nombreEstudio")
    List<Videojuego> buscarPorNombreDeEstudio(@Param("nombreEstudio") String nombreEstudio);            // [2.3] JPQL

    @Modifying        // [2.4] la consulta cambia datos         @Modifying y @Transactional que cambie datos con @Query (UPDATE o DELETE)
    @Transactional
    @Query("UPDATE Videojuego v SET v.precio = v.precio * 0.9 WHERE v.estudio.id = :estudioId")
    int aplicarDescuento(@Param("estudioId") Long estudioId);

    @Query(value = "SELECT * FROM videojuego WHERE jsonb_exists(detalles_plataforma, :plataforma)",
            nativeQuery = true)                                                                          // [2.5] SQL nativo: tabla y columna reales
    List<Videojuego> buscarPorPlataformaNativo(@Param("plataforma") String plataforma);

    @Query(value = "SELECT * FROM videojuego WHERE detalles_plataforma -> 'switch' ->> 'idApp'= :idApp",
            nativeQuery = true)                                                                          // [2.5] -> entra al JSON, ->> saca el texto
    List<Videojuego> buscarPorIdAppSwitchNativo(@Param("idApp") String idApp);
    }





