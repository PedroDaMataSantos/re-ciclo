package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.UsuarioRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.BusinessConflictException;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional

public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioResponse create(UsuarioRequest usuarioRequest) {
        Usuario usuario = toEntity(usuarioRequest);

        return toResponse(usuarioRepository.save(usuario));
    }

    public UsuarioResponse createByAdmin(UsuarioRequest usuarioRequest , TipoUsuario tipoUsuario) {
        Usuario usuario = toEntity(usuarioRequest);
        usuario.setTipoUsuario(tipoUsuario);

        return toResponse(usuarioRepository.save(usuario));
    }

    public UsuarioResponse update(Long id,UsuarioRequest usuarioRequest) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario não encontrado"));;

        usuario.setNome(usuarioRequest.nome());
        usuario.setEmail(usuarioRequest.email());
        usuario.setTelefone(usuarioRequest.telefone());

        return toResponse(usuarioRepository.save(usuario));
    }

    public UsuarioResponse updateByAdmin(Long id, UsuarioRequest usuarioRequest,TipoUsuario tipoUsuario) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario não encontrado"));
        usuario.setNome(usuarioRequest.nome());
        usuario.setEmail(usuarioRequest.email());
        usuario.setTipoUsuario(tipoUsuario);
        usuario.setTelefone(usuarioRequest.telefone());

        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse findById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario não existente"));
        return toResponse(usuario);

    }

    @Transactional(readOnly = true)
    public UsuarioResponse findByEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email).
                orElseThrow(() -> new NotFoundException("Email não existente"));
        return toResponse(usuario);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findByTipoUsuario(TipoUsuario tipoUsuario) {
        return usuarioRepository.findByTipoUsuarioOrderByNomeAsc(tipoUsuario)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findByNome(String nome) {
        return usuarioRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findByTelefone(String telefone) {
        return usuarioRepository.findByTelefoneOrderByNomeAsc(telefone)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> findAll() {
        return usuarioRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void delete(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new NotFoundException("Usuario não encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    private Usuario toEntity(UsuarioRequest usuarioRequest) {
        String senha = usuarioRequest.senha();
        if (senha != null && !senha.isBlank() && senha.length() < 8) {
            throw new BusinessConflictException("A senha deve ter pelo menos 8 caracteres.");
        }

        return new Usuario(
                usuarioRequest.nome(),
                usuarioRequest.email(),
                senha,
                usuarioRequest.telefone(),
                TipoUsuario.CIDADAO,
                LocalDateTime.now()
        );
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTelefone(),
                usuario.getTipoUsuario(),
                usuario.getDataCadastro()

        );
    }
}
