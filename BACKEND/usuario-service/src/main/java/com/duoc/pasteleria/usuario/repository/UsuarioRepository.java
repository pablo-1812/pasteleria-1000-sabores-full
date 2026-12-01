package com.duoc.pasteleria.usuario.repository;

import com.duoc.pasteleria.usuario.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByRut(String rut);

    boolean existsByRutAndIdNot(String rut, Long id);
}
