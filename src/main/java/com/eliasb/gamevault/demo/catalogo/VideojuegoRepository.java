package com.eliasb.gamevault.demo.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface VideojuegoRepository extends
        JpaRepository<Videojuego, Long>,
        JpaSpecificationExecutor<Videojuego> {
}
