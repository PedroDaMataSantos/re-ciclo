package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    boolean existsByEmail(String email);
}
