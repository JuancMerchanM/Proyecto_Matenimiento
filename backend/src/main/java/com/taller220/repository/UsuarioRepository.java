package com.taller220.repository;

import com.taller220.domain.Rol;
import com.taller220.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuario> findByRolOrderByNombreAsc(Rol rol);

    long countByRol(Rol rol);
}
