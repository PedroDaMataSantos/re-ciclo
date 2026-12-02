package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    List<Usuario> findByTipoUsuarioOrderByNomeAsc(TipoUsuario tipoUsuario);

    List<Usuario> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    List<Usuario> findByTelefoneOrderByNomeAsc(String telefone);

    List<Usuario> findAllByOrderByNomeAsc();
}
