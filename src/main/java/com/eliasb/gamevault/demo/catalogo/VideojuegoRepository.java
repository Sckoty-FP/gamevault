package com.eliasb.gamevault.demo.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
<<<<<<< HEAD
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


public interface VideojuegoRepository extends
        JpaRepository<Videojuego, Long>,
        JpaSpecificationExecutor<Videojuego> {
    @Query("SELECT v FROM Videojuego v WHERE v.estudio.nombre = :nombreEstudio")
    List<Videojuego> buscarPorNombreDeEstudio(@Param("nombreEstudio") String nombreEstudio);

    @Modifying
    @Transactional
    @Query("UPDATE Videojuego v SET v.precio = v.precio * 0.9 WHERE v.estudio.id = :estudioId")
    int aplicarDescuento(@Param("estudioId") Long estudioId);
    }





=======


public interface VideojuegoRepository extends
        JpaRepository<Videojuego, Long>,
        JpaSpecificationExecutor<Videojuego> {
}
>>>>>>> 9589044db90ee604e0afed6c2d01c0b2d69d347e
