package com.duoc.pasteleria.repository;

import com.duoc.pasteleria.models.entities.Boleta;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    @EntityGraph(attributePaths = "usuario")
    List<Boleta> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "usuario")
    List<Boleta> findByUsuarioIdOrderByIdDesc(Long usuarioId);

    boolean existsByUsuarioId(Long usuarioId);
}
