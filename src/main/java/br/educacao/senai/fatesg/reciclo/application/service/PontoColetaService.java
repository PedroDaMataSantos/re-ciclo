package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.PontoColetaRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.PontoColetaResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.PontoColeta;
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

    public PontoColetaResponse create(PontoColetaRequest request) {
        PontoColeta pontoColeta = toEntity(request);

        return toResponse(pontoColetaRepository.save(pontoColeta));
    }

    public PontoColetaResponse update(Long id, PontoColetaRequest request) {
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
    public PontoColetaResponse findById(Long id) {
        PontoColeta pontoColeta = pontoColetaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ponto de coleta não encontrado"));
        return toResponse(pontoColeta);
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findAll() {
        return pontoColetaRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findByAtivo(boolean ativo) {
        return pontoColetaRepository.findByAtivoOrderByNomeAsc(ativo)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findByNome(String nome) {
        return pontoColetaRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findByCidade(String cidade) {
        return pontoColetaRepository.findByCidadeContainingIgnoreCaseOrderByNomeAsc(cidade)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PontoColetaResponse> findByTelefone(String telefone) {
        return pontoColetaRepository.findByTelefoneOrderByNomeAsc(telefone)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void delete(Long id) {
        if (!pontoColetaRepository.existsById(id)) {
            throw new NotFoundException("Ponto de coleta não encontrado");
        }
        pontoColetaRepository.deleteById(id);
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
