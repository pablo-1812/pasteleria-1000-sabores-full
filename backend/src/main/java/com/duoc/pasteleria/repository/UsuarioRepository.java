package com.duoc.pasteleria.repository;

import com.duoc.pasteleria.models.entities.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByRut(String rut);

    boolean existsByRutAndIdNot(String rut, Long id);
}
