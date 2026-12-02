package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.CategoriaRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.CategoriaResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.BusinessConflictException;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.Categoria;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public CategoriaResponse create(CategoriaRequest request) {
        if (categoriaRepository.existsByNome(request.nome())) {
            throw new BusinessConflictException("Categoria já cadastrada");
        }
        Categoria categoria = toEntity(request);

        return toResponse(categoriaRepository.save(categoria));
    }

    public CategoriaResponse update(Long id, CategoriaRequest request) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));

        categoria.setNome(request.nome());
        categoria.setDescricao(request.descricao());

        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional(readOnly = true)
    public CategoriaResponse findById(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
        return toResponse(categoria);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> findByNome(String nome) {
        return categoriaRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> findAll() {
        return categoriaRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void delete(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new NotFoundException("Categoria não encontrada");
        }
        categoriaRepository.deleteById(id);
    }

    private Categoria toEntity(CategoriaRequest request) {
        return new Categoria(
                request.nome(),
                request.descricao()
        );
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao()
        );
    }
}
