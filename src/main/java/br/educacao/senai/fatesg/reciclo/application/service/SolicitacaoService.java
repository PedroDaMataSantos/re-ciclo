package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.SolicitacaoRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.SolicitacaoResponse;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.AccessLevelException;
import br.educacao.senai.fatesg.reciclo.application.exception.BusinessConflictException;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.ItemSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.entity.PontoColeta;
import br.educacao.senai.fatesg.reciclo.domain.entity.Residuo;
import br.educacao.senai.fatesg.reciclo.domain.entity.Solicitacao;
import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import br.educacao.senai.fatesg.reciclo.domain.estrutura.ArvoreSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusResiduo;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ItemSolicitacaoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.PontoColetaRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ResiduoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.SolicitacaoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    // Só cidadãos podem criar solicitações
    public SolicitacaoResponse create(UsuarioResponse solicitante, SolicitacaoRequest request) {
        if (solicitante.tipoUsuario() != TipoUsuario.CIDADAO) {
            throw new AccessLevelException("Apenas cidadãos podem criar solicitações.");
        }
        Long usuarioId = solicitante.id();
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
        PontoColeta pontoColeta = buscarPontoColeta(request.pontoColetaId());
        List<Residuo> residuos = validarAbertura(request, pontoColeta, usuarioId);
        Solicitacao solicitacao = solicitacaoRepository.save(toEntity(request, usuario, pontoColeta));

        for (Residuo residuo : residuos) {
            itemSolicitacaoRepository.save(new ItemSolicitacao(solicitacao, residuo));
        }

        return toResponse(solicitacao);
    }


    // Só o dono ou um administrador pode atualizar
    public SolicitacaoResponse update(Long id, SolicitacaoRequest request, UsuarioResponse usuario) {
        Solicitacao solicitacao = buscarComAcesso(id, usuario);

        if (usuario.tipoUsuario() == TipoUsuario.OPERADOR
                && !usuario.pontoColetaId().equals(request.pontoColetaId())) {
            throw new AccessLevelException("O operador não pode transferir a solicitação para outro ponto.");
        }
        solicitacao.setPontoColeta(buscarPontoColeta(request.pontoColetaId()));
        solicitacao.setTipoSolicitacao(request.tipoSolicitacao());
        solicitacao.setDataAgendada(request.dataAgendada());
        solicitacao.setEnderecoColeta(request.enderecoColeta());
        solicitacao.setObservacao(request.observacao());

        return toResponse(solicitacaoRepository.save(solicitacao));
    }

    // Só o dono ou um administrador pode consultar pelo ID
    @Transactional(readOnly = true)
    public SolicitacaoResponse findById(Long id, UsuarioResponse usuario) {
        if (usuario.tipoUsuario() == TipoUsuario.CIDADAO) {
            return treeMap(usuario.id()).buscar(id)
                    .map(this::toResponse)
                    .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
        }
        return toResponse(buscarComAcesso(id, usuario));
    }

    // Confere o acesso antes de listar os itens ou o histórico
    @Transactional(readOnly = true)
    public void verificarAcesso(Long id, UsuarioResponse usuario) {
        buscarComAcesso(id, usuario);
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findAll(UsuarioResponse usuario) {
        if (usuario.tipoUsuario() == TipoUsuario.OPERADOR) {
            return findByPontoColetaId(pontoDoOperador(usuario));
        }
        if (usuario.tipoUsuario() != TipoUsuario.ADMIN) {
            throw new AccessLevelException("Apenas administradores podem consultar todas as solicitações.");
        }
        return solicitacaoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> findByUsuarioId(Long usuarioId) {
        return treeMap(usuarioId).inOrder().stream()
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

    // Só o dono ou um administrador pode excluir
    public void delete(Long id, UsuarioResponse usuario) {
        if (usuario.tipoUsuario() == TipoUsuario.OPERADOR) {
            throw new AccessLevelException("O operador não pode excluir solicitações.");
        }
        solicitacaoRepository.delete(buscarComAcesso(id, usuario));
    }

    // A árvore recebe apenas os pedidos do usuário antes da listagem ou busca.
    private ArvoreSolicitacao treeMap(Long usuarioId) {
        ArvoreSolicitacao arvore = new ArvoreSolicitacao();
        for (Solicitacao solicitacao : solicitacaoRepository.findByUsuario_IdOrderByDataSolicitacaoDesc(usuarioId)) {
            arvore.inserir(solicitacao);
        }
        return arvore;
    }

    private Solicitacao buscarComAcesso(Long id, UsuarioResponse usuario) {
        if (usuario.tipoUsuario() == TipoUsuario.ADMIN) {
            return solicitacaoRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
        }
        if (usuario.tipoUsuario() == TipoUsuario.OPERADOR) {
            return solicitacaoRepository.findByIdAndPontoColeta_Id(id, pontoDoOperador(usuario))
                    .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
        }
        return solicitacaoRepository.findByIdAndUsuario_Id(id, usuario.id())
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
    }

    private Long pontoDoOperador(UsuarioResponse usuario) {
        if (usuario.pontoColetaId() == null) {
            throw new AccessLevelException("O operador precisa estar vinculado a um ponto de coleta.");
        }
        return usuario.pontoColetaId();
    }

    private PontoColeta buscarPontoColeta(Long id) {
        if (id == null) {
            throw new BusinessConflictException("Informe o ponto de coleta.");
        }
        return pontoColetaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ponto de coleta não encontrado"));
    }

    private List<Residuo> validarAbertura(SolicitacaoRequest request, PontoColeta pontoColeta, Long usuarioId) {
        if (!pontoColeta.isAtivo()) {
            throw new BusinessConflictException("O ponto de coleta está inativo.");
        }
        if (request.tipoSolicitacao() == null) {
            throw new BusinessConflictException("Informe o tipo da solicitação.");
        }
        if (request.dataAgendada() != null && request.dataAgendada().isBefore(LocalDate.now())) {
            throw new BusinessConflictException("A data agendada não pode estar no passado.");
        }
        if (request.tipoSolicitacao() == TipoSolicitacao.COLETA
                && (request.enderecoColeta() == null || request.enderecoColeta().isBlank())) {
            throw new BusinessConflictException("Informe o endereço da coleta.");
        }
        if (request.residuoIds() == null || request.residuoIds().isEmpty()) {
            throw new BusinessConflictException("Selecione pelo menos um resíduo.");
        }

        List<Residuo> residuos = new ArrayList<>();
        Set<Long> idsSelecionados = new HashSet<>();
        for (Long residuoId : request.residuoIds()) {
            if (residuoId == null || !idsSelecionados.add(residuoId)) {
                throw new BusinessConflictException("Selecione resíduos válidos, sem repetir o mesmo resíduo.");
            }
            Residuo residuo = residuoRepository.findByIdAndUsuario_Id(residuoId, usuarioId)
                    .orElseThrow(() -> new NotFoundException("Resíduo não encontrado"));
            if (residuo.getStatus() != StatusResiduo.DISPONIVEL) {
                throw new BusinessConflictException("Selecione apenas resíduos disponíveis.");
            }
            residuos.add(residuo);
        }
        return residuos;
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
