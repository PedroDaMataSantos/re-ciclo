package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.ResiduoRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.ResiduoResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.AccessLevelException;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.Categoria;
import br.educacao.senai.fatesg.reciclo.domain.entity.Residuo;
import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusResiduo;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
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

    // Só o dono pode atualizar
    public ResiduoResponse update(Long id, Long usuarioId, ResiduoRequest request) {
        Residuo residuo = buscarResiduoDoUsuario(id, usuarioId);

        residuo.setCategoria(buscarCategoria(request.categoriaId()));
        residuo.setNome(request.nome());
        residuo.setDescricao(request.descricao());
        residuo.setQuantidade(request.quantidade());
        residuo.setPesoKg(request.pesoKg());

        return toResponse(residuoRepository.save(residuo));
    }

    // Só o dono pode consultar pelo ID
    @Transactional(readOnly = true)
    public ResiduoResponse findByIdAndUsuarioId(Long id, Long usuarioId) {
        return toResponse(buscarResiduoDoUsuario(id, usuarioId));
    }

    // Só administradores podem listar todos os resíduos
    @Transactional(readOnly = true)
    public List<ResiduoResponse> findAll(TipoUsuario perfil) {
        exigirAdministrador(perfil);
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

    // Só administradores podem consultar resíduos de todos os usuários por categoria
    @Transactional(readOnly = true)
    public List<ResiduoResponse> findByCategoriaId(Long categoriaId, TipoUsuario perfil) {
        exigirAdministrador(perfil);
        return residuoRepository.findByCategoria_IdOrderByNomeAsc(categoriaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponse> findByNome(String nome, TipoUsuario perfil) {
        exigirAdministrador(perfil);
        return residuoRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResiduoResponse> findByStatus(StatusResiduo status, TipoUsuario perfil) {
        exigirAdministrador(perfil);
        return residuoRepository.findByStatusOrderByDataCadastroDesc(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Só o dono pode excluir
    public void delete(Long id, Long usuarioId) {
        residuoRepository.delete(buscarResiduoDoUsuario(id, usuarioId));
    }

    private Residuo buscarResiduoDoUsuario(Long id, Long usuarioId) {
        return residuoRepository.findByIdAndUsuario_Id(id, usuarioId)
                .orElseThrow(() -> new NotFoundException("Resíduo não encontrado"));
    }

    private void exigirAdministrador(TipoUsuario perfil) {
        if (perfil != TipoUsuario.ADMIN) {
            throw new AccessLevelException("Apenas administradores podem consultar resíduos de todos os usuários.");
        }
    }

    // Carrega a categoria que será associada ao resíduo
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
