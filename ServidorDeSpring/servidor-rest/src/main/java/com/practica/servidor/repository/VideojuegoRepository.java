package com.practica.servidor.repository;

import com.practica.servidor.entity.Videojuego;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VideojuegoRepository extends JpaRepository<Videojuego, Long> {

    @Query("SELECT v FROM Videojuego v WHERE " +
            "(:titulo IS NULL OR LOWER(v.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))) AND " +
            "(:genero IS NULL OR LOWER(v.genero) = LOWER(:genero)) AND " +
            "(:precioMaximo IS NULL OR v.precio <= :precioMaximo)")
    Page<Videojuego> buscarConFiltrosAvanzados(
            @Param("titulo") String titulo,
            @Param("genero") String genero,
            @Param("precioMaximo") Double precioMaximo,
            Pageable pageable
    );
}