package br.educacao.senai.fatesg.reciclo.repository;

import br.educacao.senai.fatesg.reciclo.entity.ItemSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemSolicitacaoRepository extends JpaRepository<ItemSolicitacao, Long> {
    List<ItemSolicitacao> findBySolicitacao_IdOrderByIdAsc(Integer solicitacaoId);
}
