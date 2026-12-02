package com.duoc.pasteleria.repository;

import com.duoc.pasteleria.models.entities.DetalleBoleta;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {

    @EntityGraph(attributePaths = {"boleta", "producto"})
    List<DetalleBoleta> findAllByOrderByIdAsc();

    boolean existsByProductoId(Long productoId);
}
