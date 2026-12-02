package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.HistoricoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoStatusRepository extends JpaRepository<HistoricoStatus, Integer> {
    List<HistoricoStatus> findBySolicitacao_IdOrderByDataAlteracaoAscIdAsc(Integer solicitacaoId);

    List<HistoricoStatus> findBySolicitacao_IdAndSolicitacao_Usuario_IdOrderByDataAlteracaoAscIdAsc(Integer solicitacaoId, Integer usuarioId);
}
