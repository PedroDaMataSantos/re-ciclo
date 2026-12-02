package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.Solicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoSolicitacao;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {
    List<Solicitacao> findByUsuario_IdOrderByDataSolicitacaoDesc(Integer usuarioId);

    List<Solicitacao> findByPontoColeta_IdAndStatusOrderByDataSolicitacaoDesc(
            Long pontoColetaId, StatusSolicitacao status);

    List<Solicitacao> findByPontoColeta_IdOrderByDataSolicitacaoDesc(Long pontoColetaId);

    List<Solicitacao> findByStatusOrderByDataSolicitacaoDesc(StatusSolicitacao status);

    List<Solicitacao> findByTipoSolicitacaoOrderByDataSolicitacaoDesc(TipoSolicitacao tipoSolicitacao);

    List<Solicitacao> findByDataAgendadaOrderByDataSolicitacaoDesc(LocalDate dataAgendada);

    List<Solicitacao> findByDataAgendadaBetweenOrderByDataSolicitacaoDesc(LocalDate inicio, LocalDate fim);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Solicitacao> findForUpdateById(Integer id);
}
