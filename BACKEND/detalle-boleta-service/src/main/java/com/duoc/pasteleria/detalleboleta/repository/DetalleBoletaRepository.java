package com.duoc.pasteleria.detalleboleta.repository;

import com.duoc.pasteleria.detalleboleta.model.DetalleBoleta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {

    List<DetalleBoleta> findByBoletaIdOrderByIdAsc(Long boletaId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from DetalleBoleta d where d.boletaId = :boletaId")
    int borrarPorBoletaId(@Param("boletaId") Long boletaId);
}
