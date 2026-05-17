package com.practica.servidor.controller;

import com.practica.servidor.entity.Videojuego;
import com.practica.servidor.repository.VideojuegoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/videojuegos")
@Tag(name = "Videojuegos", description = "Operaciones de gestión del almacn de videojuegos")
public class VideojuegoController {

    @Autowired
    private VideojuegoRepository juegoRepository;

    @PostMapping("/carga-inicial")
    @Operation(summary = "Carga inicial masiva", description = "Introduce una lista de videojuegos de golpe en la base de datos H2.")
    public ResponseEntity<List<Videojuego>> insertarMuchos(@RequestBody List<Videojuego> videojuegos) {
        List<Videojuego> guardados = juegoRepository.saveAll(videojuegos);
        return new ResponseEntity<>(guardados, HttpStatus.CREATED);
    }

    @PostMapping
    @Operation(summary = "Crear un videojuego", description = "Añade UN videojuego nuevo a la base de datos.")
    public ResponseEntity<Videojuego> crearUno(@RequestBody Videojuego videojuego) {
        Videojuego guardado = juegoRepository.save(videojuego);
        return new ResponseEntity<>(guardado, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Buscar y filtrar videojuegos", description = "Obtiene los videojuegos. Permite filtrar por título, género y precio máximo.")
    public ResponseEntity<Page<Videojuego>> obtenerTodos(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Sort orden = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable paginacion = PageRequest.of(page, size, orden);

        Page<Videojuego> resultado = juegoRepository.buscarConFiltrosAvanzados(titulo, genero, precioMax, paginacion);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID", description = "Devuelve los detalles de un videojuego específico buscando por su numero id.")
    public ResponseEntity<Videojuego> obtenerPorId(@PathVariable Long id) {
        Optional<Videojuego> juego = juegoRepository.findById(id);
        return juego.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar videojuego", description = "Modifica los datos de un videojuego existente.")
    public ResponseEntity<Videojuego> actualizar(@PathVariable Long id, @RequestBody Videojuego detallesNuevos) {
        return juegoRepository.findById(id).map(juegoExistente -> {
            juegoExistente.setTitulo(detallesNuevos.getTitulo());
            juegoExistente.setGenero(detallesNuevos.getGenero());
            juegoExistente.setAnioLanzamiento(detallesNuevos.getAnioLanzamiento());
            juegoExistente.setPrecio(detallesNuevos.getPrecio());
            Videojuego actualizado = juegoRepository.save(juegoExistente);
            return ResponseEntity.ok(actualizado);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar videojuego", description = "Elimina de forma permanente un videojuego de la base de datos.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (juegoRepository.existsById(id)) {
            juegoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}