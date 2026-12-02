package br.educacao.senai.fatesg.reciclo.repository;

import br.educacao.senai.fatesg.reciclo.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    boolean existsByEmail(String email);
}
