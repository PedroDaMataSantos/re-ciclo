package br.educacao.senai.fatesg.reciclo.repository;

import br.educacao.senai.fatesg.reciclo.entity.PontoColeta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PontoColetaRepository extends JpaRepository<PontoColeta, Long> {
    List<PontoColeta> findByAtivoTrueOrderByNomeAsc();

    Optional<PontoColeta> findByIdAndAtivoTrue(Long id);
}
