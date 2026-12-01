package com.duoc.pasteleria.boleta.repository;

import com.duoc.pasteleria.boleta.model.Boleta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    List<Boleta> findByUsuarioIdOrderByIdDesc(Long usuarioId);
}
