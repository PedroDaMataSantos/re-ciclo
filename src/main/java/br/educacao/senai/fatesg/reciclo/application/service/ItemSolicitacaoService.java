package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.response.ItemSolicitacaoResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.ItemSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.entity.Residuo;
import br.educacao.senai.fatesg.reciclo.domain.entity.Solicitacao;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ItemSolicitacaoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ResiduoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    public ItemSolicitacaoResponse create(Long solicitacaoId, Long residuoId) {
        Solicitacao solicitacao = solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
        Residuo residuo = residuoRepository.findById(residuoId)
                .orElseThrow(() -> new NotFoundException("Resíduo não encontrado"));

        ItemSolicitacao item = toEntity(solicitacao, residuo);

        return toResponse(itemSolicitacaoRepository.save(item));
    }

    @Transactional(readOnly = true)
    public ItemSolicitacaoResponse findById(Long id) {
        ItemSolicitacao item = itemSolicitacaoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Item de solicitação não encontrado"));
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public List<ItemSolicitacaoResponse> findAll() {
        return itemSolicitacaoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ItemSolicitacaoResponse> findBySolicitacaoId(Long solicitacaoId) {
        return itemSolicitacaoRepository.findBySolicitacao_IdOrderByIdAsc(solicitacaoId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ItemSolicitacaoResponse> findByResiduoId(Long residuoId) {
        return itemSolicitacaoRepository.findByResiduo_IdOrderByIdAsc(residuoId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void delete(Long id) {
        if (!itemSolicitacaoRepository.existsById(id)) {
            throw new NotFoundException("Item de solicitação não encontrado");
        }
        itemSolicitacaoRepository.deleteById(id);
    }

    private ItemSolicitacao toEntity(Solicitacao solicitacao, Residuo residuo) {
        return new ItemSolicitacao(solicitacao, residuo);
    }

    private ItemSolicitacaoResponse toResponse(ItemSolicitacao itemSolicitacao) {
        return new ItemSolicitacaoResponse(
                itemSolicitacao.getId(),
                itemSolicitacao.getSolicitacao().getId(),
                itemSolicitacao.getResiduo().getId()
        );
    }
}
