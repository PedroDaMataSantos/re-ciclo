package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ItemSolicitacaoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ResiduoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ItemSolicitacaoService {
    private final ItemSolicitacaoRepository itemSolicitacaoRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final ResiduoRepository residuoRepository;

    public ItemSolicitacaoService(ItemSolicitacaoRepository itemSolicitacaoRepository,
                              SolicitacaoRepository solicitacaoRepository,
                              ResiduoRepository residuoRepository) {
        this.itemSolicitacaoRepository = itemSolicitacaoRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.residuoRepository = residuoRepository;
    }
}
