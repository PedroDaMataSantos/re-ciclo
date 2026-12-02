package br.educacao.senai.fatesg.reciclo.repository;

import br.educacao.senai.fatesg.reciclo.entity.Solicitacao;
import br.educacao.senai.fatesg.reciclo.enums.StatusSolicitacao;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Integer> {
    List<Solicitacao> findByUsuario_IdOrderByDataSolicitacaoDesc(Integer usuarioId);

    List<Solicitacao> findByPontoColeta_IdAndStatusOrderByDataSolicitacaoDesc(
            Long pontoColetaId, StatusSolicitacao status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Solicitacao> findForUpdateById(Integer id);
}
