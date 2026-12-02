package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.ItemSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemSolicitacaoRepository extends JpaRepository<ItemSolicitacao, Long> {
    List<ItemSolicitacao> findBySolicitacao_IdOrderByIdAsc(Long solicitacaoId);

    List<ItemSolicitacao> findByResiduo_IdOrderByIdAsc(Long residuoId);
}
