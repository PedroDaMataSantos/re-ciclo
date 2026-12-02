package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNome(String nome);

    List<Categoria> findAllByOrderByNomeAsc();

    List<Categoria> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
}
