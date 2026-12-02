package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.response.HistoricoStatusResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.HistoricoStatus;
import br.educacao.senai.fatesg.reciclo.domain.entity.Solicitacao;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.HistoricoStatusRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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

    public HistoricoStatusResponse create(Long solicitacaoId, String statusAnterior, String statusNovo) {
        Solicitacao solicitacao = solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));

        HistoricoStatus historicoStatus = toEntity(solicitacao, statusAnterior, statusNovo);

        return toResponse(historicoStatusRepository.save(historicoStatus));
    }

    public HistoricoStatusResponse update(Long id, String statusAnterior, String statusNovo) {
        HistoricoStatus historicoStatus = historicoStatusRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Histórico de status não encontrado"));

        historicoStatus.setStatusAnterior(statusAnterior);
        historicoStatus.setStatusNovo(statusNovo);

        return toResponse(historicoStatusRepository.save(historicoStatus));
    }

    @Transactional(readOnly = true)
    public HistoricoStatusResponse findById(Long id) {
        HistoricoStatus historicoStatus = historicoStatusRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Histórico de status não encontrado"));
        return toResponse(historicoStatus);
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> findAll() {
        return historicoStatusRepository.findAllByOrderByDataAlteracaoDescIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> findBySolicitacaoId(Long solicitacaoId) {
        return historicoStatusRepository.findBySolicitacao_IdOrderByDataAlteracaoAscIdAsc(solicitacaoId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> findBySolicitacaoIdAndUsuarioId(Long solicitacaoId, Long usuarioId) {
        return historicoStatusRepository.findBySolicitacao_IdAndSolicitacao_Usuario_IdOrderByDataAlteracaoAscIdAsc(solicitacaoId, usuarioId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> findByStatusNovo(String statusNovo) {
        return historicoStatusRepository.findByStatusNovoOrderByDataAlteracaoDescIdDesc(statusNovo)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> findByStatusAnterior(String statusAnterior) {
        return historicoStatusRepository.findByStatusAnteriorOrderByDataAlteracaoDescIdDesc(statusAnterior)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void delete(Long id) {
        if (!historicoStatusRepository.existsById(id)) {
            throw new NotFoundException("Histórico de status não encontrado");
        }
        historicoStatusRepository.deleteById(id);
    }

    private HistoricoStatus toEntity(Solicitacao solicitacao, String statusAnterior, String statusNovo) {
        return new HistoricoStatus(
                solicitacao,
                statusAnterior,
                statusNovo,
                LocalDateTime.now()
        );
    }

    private HistoricoStatusResponse toResponse(HistoricoStatus historicoStatus) {
        return new HistoricoStatusResponse(
                historicoStatus.getId(),
                historicoStatus.getSolicitacao().getId(),
                historicoStatus.getStatusAnterior(),
                historicoStatus.getStatusNovo(),
                historicoStatus.getDataAlteracao()
        );
    }
}
