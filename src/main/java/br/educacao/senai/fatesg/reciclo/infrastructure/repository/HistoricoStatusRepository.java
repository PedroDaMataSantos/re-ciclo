package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.HistoricoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoStatusRepository extends JpaRepository<HistoricoStatus, Long> {
    List<HistoricoStatus> findAllByOrderByDataAlteracaoDescIdDesc();

    List<HistoricoStatus> findBySolicitacao_IdOrderByDataAlteracaoAscIdAsc(Long solicitacaoId);

    List<HistoricoStatus> findBySolicitacao_IdAndSolicitacao_Usuario_IdOrderByDataAlteracaoAscIdAsc(Long solicitacaoId, Long usuarioId);

    List<HistoricoStatus> findByStatusNovoOrderByDataAlteracaoDescIdDesc(String statusNovo);

    List<HistoricoStatus> findByStatusAnteriorOrderByDataAlteracaoDescIdDesc(String statusAnterior);
}
