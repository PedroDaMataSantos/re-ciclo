package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.PontoColetaRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.PontoColetaResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.AccessLevelException;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.PontoColeta;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.PontoColetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PontoColetaService {
    private final PontoColetaRepository pontoColetaRepository;

    public PontoColetaService(PontoColetaRepository pontoColetaRepository) {
        this.pontoColetaRepository = pontoColetaRepository;
    }

    // Só administradores podem criar
    public PontoColetaResponse create(PontoColetaRequest request, TipoUsuario perfil) {
        exigirAdministrador(perfil);
        PontoColeta pontoColeta = toEntity(request);

        return toResponse(pontoColetaRepository.save(pontoColeta));
    }

    // Só administradores podem atualizar
    public PontoColetaResponse update(Long id, PontoColetaRequest request, TipoUsuario perfil) {
        exigirAdministrador(perfil);
        PontoColeta pontoColeta = pontoColetaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ponto de coleta não encontrado"));

        pontoColeta.setNome(request.nome());
        pontoColeta.setEndereco(request.endereco());
        pontoColeta.setCidade(request.cidade());
        pontoColeta.setTelefone(request.telefone());
        pontoColeta.setHorario(request.horario());
        pontoColeta.setAtivo(request.ativo());

        return toResponse(pontoColetaRepository.save(pontoColeta));
    }

    @Transactional(readOnly = true)
    public PontoColetaResponse findById(Long id, TipoUsuario perfil) {
        var pontoVisivel = perfil == TipoUsuario.ADMIN
                ? pontoColetaRepository.findById(id)
                : pontoColetaRepository.findByIdAndAtivoTrue(id);
        PontoColeta pontoColeta = pontoVisivel
                .orElseThrow(() -> new NotFoundException("Ponto de coleta não encontrado"));
        return toResponse(pontoColeta);
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findAll(TipoUsuario perfil) {
        List<PontoColeta> pontos = perfil == TipoUsuario.ADMIN
                ? pontoColetaRepository.findAllByOrderByNomeAsc()
                : pontoColetaRepository.findByAtivoTrueOrderByNomeAsc();
        return pontos
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findByAtivo(boolean ativo, TipoUsuario perfil) {
        if (!ativo && perfil != TipoUsuario.ADMIN) {
            return List.of();
        }
        return pontoColetaRepository.findByAtivoOrderByNomeAsc(ativo)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findByNome(String nome, TipoUsuario perfil) {
        return filtrarVisiveis(pontoColetaRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome), perfil);
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findByCidade(String cidade, TipoUsuario perfil) {
        return filtrarVisiveis(pontoColetaRepository.findByCidadeContainingIgnoreCaseOrderByNomeAsc(cidade), perfil);
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findByTelefone(String telefone, TipoUsuario perfil) {
        return filtrarVisiveis(pontoColetaRepository.findByTelefoneOrderByNomeAsc(telefone), perfil);
    }

    // Só administradores podem excluir
    public void delete(Long id, TipoUsuario perfil) {
        exigirAdministrador(perfil);
        if (!pontoColetaRepository.existsById(id)) {
            throw new NotFoundException("Ponto de coleta não encontrado");
        }
        pontoColetaRepository.deleteById(id);
    }

    private List<PontoColetaResponse> filtrarVisiveis(List<PontoColeta> pontos, TipoUsuario perfil) {
        return pontos.stream()
                .filter(ponto -> perfil == TipoUsuario.ADMIN || ponto.isAtivo())
                .map(this::toResponse)
                .toList();
    }

    private void exigirAdministrador(TipoUsuario perfil) {
        if (perfil != TipoUsuario.ADMIN) {
            throw new AccessLevelException("Apenas administradores podem alterar pontos de coleta.");
        }
    }

    private PontoColeta toEntity(PontoColetaRequest request) {
        return new PontoColeta(
                request.nome(),
                request.endereco(),
                request.cidade(),
                request.telefone(),
                request.horario(),
                true
        );
    }

    private PontoColetaResponse toResponse(PontoColeta pontoColeta) {
        return new PontoColetaResponse(
                pontoColeta.getId(),
                pontoColeta.getNome(),
                pontoColeta.getEndereco(),
                pontoColeta.getCidade(),
                pontoColeta.getTelefone(),
                pontoColeta.getHorario(),
                pontoColeta.isAtivo()
        );
    }
}
