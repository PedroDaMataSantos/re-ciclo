package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.SolicitacaoRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.SolicitacaoResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.ItemSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.entity.PontoColeta;
import br.educacao.senai.fatesg.reciclo.domain.entity.Residuo;
import br.educacao.senai.fatesg.reciclo.domain.entity.Solicitacao;
import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoSolicitacao;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ItemSolicitacaoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.PontoColetaRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ResiduoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.SolicitacaoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class SolicitacaoService {

    private final SolicitacaoRepository solicitacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PontoColetaRepository pontoColetaRepository;
    private final ResiduoRepository residuoRepository;
    private final ItemSolicitacaoRepository itemSolicitacaoRepository;

    public SolicitacaoService(SolicitacaoRepository solicitacaoRepository, UsuarioRepository usuarioRepository, PontoColetaRepository pontoColetaRepository, ResiduoRepository residuoRepository, ItemSolicitacaoRepository itemSolicitacaoRepository) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.pontoColetaRepository = pontoColetaRepository;
        this.residuoRepository = residuoRepository;
        this.itemSolicitacaoRepository = itemSolicitacaoRepository;
    }

    public SolicitacaoResponse create(Long usuarioId, SolicitacaoRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
        PontoColeta pontoColeta = buscarPontoColeta(request.pontoColetaId());
        Solicitacao solicitacao = solicitacaoRepository.save(toEntity(request, usuario, pontoColeta));

        if (request.residuoIds() != null) {
            for (Long residuoId : request.residuoIds()) {
                Residuo residuo = residuoRepository.findById(residuoId)
                        .orElseThrow(() -> new NotFoundException("Resíduo não encontrado"));
                itemSolicitacaoRepository.save(new ItemSolicitacao(solicitacao, residuo));
            }
        }

        return toResponse(solicitacao);
    }

    public SolicitacaoResponse update(Long id, SolicitacaoRequest request) {
        Solicitacao solicitacao = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));

        solicitacao.setPontoColeta(buscarPontoColeta(request.pontoColetaId()));
        solicitacao.setTipoSolicitacao(request.tipoSolicitacao());
        solicitacao.setDataAgendada(request.dataAgendada());
        solicitacao.setEnderecoColeta(request.enderecoColeta());
        solicitacao.setObservacao(request.observacao());

        return toResponse(solicitacaoRepository.save(solicitacao));
    }

    @Transactional(readOnly = true)
    public SolicitacaoResponse findById(Long id) {
        Solicitacao solicitacao = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
        return toResponse(solicitacao);
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findAll() {
        return solicitacaoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findByUsuarioId(Long usuarioId) {
        return solicitacaoRepository.findByUsuario_IdOrderByDataSolicitacaoDesc(usuarioId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findByPontoColetaId(Long pontoColetaId) {
        return solicitacaoRepository.findByPontoColeta_IdOrderByDataSolicitacaoDesc(pontoColetaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findByStatus(StatusSolicitacao status) {
        return solicitacaoRepository.findByStatusOrderByDataSolicitacaoDesc(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findByTipoSolicitacao(TipoSolicitacao tipoSolicitacao) {
        return solicitacaoRepository.findByTipoSolicitacaoOrderByDataSolicitacaoDesc(tipoSolicitacao)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findByDataAgendada(LocalDate dataAgendada) {
        return solicitacaoRepository.findByDataAgendadaOrderByDataSolicitacaoDesc(dataAgendada)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findByDataAgendadaBetween(LocalDate inicio, LocalDate fim) {
        return solicitacaoRepository.findByDataAgendadaBetweenOrderByDataSolicitacaoDesc(inicio, fim)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findByPontoColetaIdAndStatus(Long pontoColetaId, StatusSolicitacao status) {
        return solicitacaoRepository.findByPontoColeta_IdAndStatusOrderByDataSolicitacaoDesc(pontoColetaId, status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void delete(Long id) {
        if (!solicitacaoRepository.existsById(id)) {
            throw new NotFoundException("Solicitação não encontrada");
        }
        solicitacaoRepository.deleteById(id);
    }

    private PontoColeta buscarPontoColeta(Long id) {
        return pontoColetaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ponto de coleta não encontrado"));
    }

    private Solicitacao toEntity(SolicitacaoRequest request, Usuario usuario, PontoColeta pontoColeta) {
        return new Solicitacao(
                usuario,
                pontoColeta,
                request.tipoSolicitacao(),
                StatusSolicitacao.PENDENTE,
                LocalDateTime.now(),
                request.dataAgendada(),
                request.enderecoColeta(),
                request.observacao()
        );
    }

    private SolicitacaoResponse toResponse(Solicitacao solicitacao) {
        return new SolicitacaoResponse(
                solicitacao.getId(),
                solicitacao.getUsuario().getId(),
                solicitacao.getPontoColeta().getId(),
                solicitacao.getTipoSolicitacao(),
                solicitacao.getStatus(),
                solicitacao.getDataSolicitacao(),
                solicitacao.getDataAgendada(),
                solicitacao.getEnderecoColeta(),
                solicitacao.getObservacao()
        );
    }
}
