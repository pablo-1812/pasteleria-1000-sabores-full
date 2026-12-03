package com.duoc.pasteleria.services;

import com.duoc.pasteleria.exception.ConflictException;
import com.duoc.pasteleria.exception.NotFoundException;
import com.duoc.pasteleria.models.dto.UsuarioCreateRequest;
import com.duoc.pasteleria.models.dto.UsuarioResponse;
import com.duoc.pasteleria.models.dto.UsuarioUpdateRequest;
import com.duoc.pasteleria.models.entities.Rol;
import com.duoc.pasteleria.models.entities.Usuario;
import com.duoc.pasteleria.repository.BoletaRepository;
import com.duoc.pasteleria.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CRUD de usuarios (solo ADMIN; lo exige SecurityConfig). */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll(Sort.by("id")).stream().map(Mapper::usuario).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return Mapper.usuario(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest request) {
        String email = AuthService.normalizarEmail(request.email());
        String rut = AuthService.normalizarRut(request.rut());
        if (repository.existsByEmail(email)) {
            throw new ConflictException("Ya existe un usuario con ese email");
        }
        if (rut != null && repository.existsByRut(rut)) {
            throw new ConflictException("Ya existe un usuario con ese RUT");
        }
        Usuario usuario = Usuario.builder()
                .rut(rut)
                .nombre(request.nombre().trim())
                .apellido(request.apellido().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .rol(request.rol().name())
                .activo(request.activo() == null ? Boolean.TRUE : request.activo())
                .build();
        return guardar(usuario);
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest request, Long idQuienEdita) {
        Usuario usuario = buscar(id);
        String email = AuthService.normalizarEmail(request.email());
        String rut = AuthService.normalizarRut(request.rut());
        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictException("Ya existe un usuario con ese email");
        }
        if (rut != null && repository.existsByRutAndIdNot(rut, id)) {
            throw new ConflictException("Ya existe un usuario con ese RUT");
        }
        // Un ADMIN no puede quitarse a sí mismo el acceso: se quedaría sin forma de entrar.
        if (id.equals(idQuienEdita) && (request.rol() != Rol.ADMIN || !Boolean.TRUE.equals(request.activo()))) {
            throw new ConflictException("No puedes quitarte el rol ADMIN ni desactivar tu propio usuario");
        }
        usuario.setRut(rut);
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setEmail(email);
        usuario.setRol(request.rol().name());
        usuario.setActivo(request.activo());
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        return guardar(usuario);
    }

    @Transactional
    public void eliminar(Long id, Long idQuienElimina) {
        if (id.equals(idQuienElimina)) {
            throw new ConflictException("No puedes eliminar tu propio usuario");
        }
        Usuario usuario = buscar(id);
        if (boletaRepository.existsByUsuarioId(id)) {
            throw new ConflictException("No se puede eliminar el usuario porque tiene boletas asociadas. Puedes desactivarlo");
        }
        repository.delete(usuario);
    }

    private UsuarioResponse guardar(Usuario usuario) {
        try {
            return Mapper.usuario(repository.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Ya existe un usuario con ese email o RUT");
        }
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario con id " + id + " no encontrado"));
    }
}
