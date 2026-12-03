package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.CategoriaRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.CategoriaResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.AccessLevelException;
import br.educacao.senai.fatesg.reciclo.application.exception.BusinessConflictException;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.Categoria;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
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

    //So administradores podem criar
    public CategoriaResponse create(CategoriaRequest request, TipoUsuario perfil) {
        exigirAdministrador(perfil);
        if (categoriaRepository.existsByNome(request.nome())) {
            throw new BusinessConflictException("Categoria já cadastrada");
        }
        Categoria categoria = toEntity(request);

        return toResponse(categoriaRepository.save(categoria));
    }

    //So administradores podem atualizar
    public CategoriaResponse update(Long id, CategoriaRequest request, TipoUsuario perfil) {
        exigirAdministrador(perfil);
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

    //So administradores podem deletar
    public void delete(Long id, TipoUsuario perfil) {
        exigirAdministrador(perfil);
        if (!categoriaRepository.existsById(id)) {
            throw new NotFoundException("Categoria não encontrada");
        }
        categoriaRepository.deleteById(id);
    }

    private void exigirAdministrador(TipoUsuario perfil) {
        if (perfil != TipoUsuario.ADMIN) {
            throw new AccessLevelException("Apenas administradores podem alterar categorias.");
        }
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
