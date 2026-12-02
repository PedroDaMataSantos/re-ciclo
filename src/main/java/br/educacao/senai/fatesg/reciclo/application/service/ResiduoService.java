package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.ResiduoRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.ResiduoResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.Categoria;
import br.educacao.senai.fatesg.reciclo.domain.entity.Residuo;
import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusResiduo;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.CategoriaRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ResiduoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ResiduoService {
    private final ResiduoRepository residuoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;

    public ResiduoService(ResiduoRepository residuoRepository,
                          UsuarioRepository usuarioRepository,
                          CategoriaRepository categoriaRepository) {
        this.residuoRepository = residuoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public ResiduoResponse create(Long usuarioId, ResiduoRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
        Categoria categoria = buscarCategoria(request.categoriaId());

        Residuo residuo = toEntity(request, usuario, categoria);

        return toResponse(residuoRepository.save(residuo));
    }

    public ResiduoResponse update(Long id, ResiduoRequest request) {
        Residuo residuo = residuoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resíduo não encontrado"));

        residuo.setCategoria(buscarCategoria(request.categoriaId()));
        residuo.setNome(request.nome());
        residuo.setDescricao(request.descricao());
        residuo.setQuantidade(request.quantidade());
        residuo.setPesoKg(request.pesoKg());

        return toResponse(residuoRepository.save(residuo));
    }

    @Transactional(readOnly = true)
    public ResiduoResponse findById(Long id) {
        Residuo residuo = residuoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resíduo não encontrado"));
        return toResponse(residuo);
    }

    @Transactional(readOnly = true)
    public ResiduoResponse findByIdAndUsuarioId(Long id, Long usuarioId) {
        Residuo residuo = residuoRepository.findByIdAndUsuario_Id(id, usuarioId)
                .orElseThrow(() -> new NotFoundException("Resíduo não encontrado"));
        return toResponse(residuo);
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponse> findAll() {
        return residuoRepository.findAllByOrderByDataCadastroDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponse> findByUsuarioId(Long usuarioId) {
        return residuoRepository.findByUsuario_IdOrderByDataCadastroDesc(usuarioId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponse> findByUsuarioIdAndStatus(Long usuarioId, StatusResiduo status) {
        return residuoRepository.findByUsuario_IdAndStatusOrderByNomeAsc(usuarioId, status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponse> findByCategoriaId(Long categoriaId) {
        return residuoRepository.findByCategoria_IdOrderByNomeAsc(categoriaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponse> findByNome(String nome) {
        return residuoRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponse> findByStatus(StatusResiduo status) {
        return residuoRepository.findByStatusOrderByDataCadastroDesc(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void delete(Long id) {
        if (!residuoRepository.existsById(id)) {
            throw new NotFoundException("Resíduo não encontrado");
        }
        residuoRepository.deleteById(id);
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
    }

    private Residuo toEntity(ResiduoRequest request, Usuario usuario, Categoria categoria) {
        return new Residuo(
                usuario,
                categoria,
                request.nome(),
                request.descricao(),
                request.quantidade(),
                request.pesoKg(),
                StatusResiduo.DISPONIVEL,
                LocalDateTime.now()
        );
    }

    private ResiduoResponse toResponse(Residuo residuo) {
        return new ResiduoResponse(
                residuo.getId(),
                residuo.getCategoria().getId(),
                residuo.getNome(),
                residuo.getDescricao(),
                residuo.getQuantidade(),
                residuo.getPesoKg(),
                residuo.getStatus(),
                residuo.getDataCadastro()
        );
    }
}
