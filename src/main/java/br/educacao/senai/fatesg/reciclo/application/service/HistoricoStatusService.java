package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.infrastructure.repository.HistoricoStatusRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class HistoricoStatusService {
    private final HistoricoStatusRepository historicoStatusRepository;
    private final SolicitacaoRepository solicitacaoRepository;

    public HistoricoStatusService(HistoricoStatusRepository historicoStatusRepository,
                              SolicitacaoRepository solicitacaoRepository) {
        this.historicoStatusRepository = historicoStatusRepository;
        this.solicitacaoRepository = solicitacaoRepository;
    }
}
