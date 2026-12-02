package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.PontoColeta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PontoColetaRepository extends JpaRepository<PontoColeta, Long> {
    List<PontoColeta> findAllByOrderByNomeAsc();

    List<PontoColeta> findByAtivoTrueOrderByNomeAsc();

    List<PontoColeta> findByAtivoOrderByNomeAsc(boolean ativo);

    Optional<PontoColeta> findByIdAndAtivoTrue(Long id);

    List<PontoColeta> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    List<PontoColeta> findByCidadeContainingIgnoreCaseOrderByNomeAsc(String cidade);

    List<PontoColeta> findByTelefoneOrderByNomeAsc(String telefone);
}
