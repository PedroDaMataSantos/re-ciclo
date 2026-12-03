package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.request.UsuarioRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.request.LoginRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.BusinessConflictException;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.PontoColeta;
import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.PontoColetaRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional

public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PontoColetaRepository pontoColetaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PontoColetaRepository pontoColetaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.pontoColetaRepository = pontoColetaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Optional<UsuarioResponse> login(LoginRequest request) {
        if (request.email() == null || request.email().isBlank()
                || request.senha() == null || request.senha().isBlank()
                || excedeLimiteBcrypt(request.senha())) {
            return Optional.empty();
        }

        return usuarioRepository.findByEmail(request.email().trim())
                .filter(usuario -> passwordEncoder.matches(request.senha(), usuario.getSenhaHash()))
                .map(this::toResponse);
    }

    public UsuarioResponse create(UsuarioRequest usuarioRequest) {
        Usuario usuario = toEntity(usuarioRequest);

        return toResponse(usuarioRepository.save(usuario));
    }

    public UsuarioResponse createByAdmin(UsuarioRequest usuarioRequest , TipoUsuario tipoUsuario) {
        Usuario usuario = toEntity(usuarioRequest);
        usuario.setTipoUsuario(tipoUsuario);
        usuario.setPontoColeta(buscarPontoDoOperador(tipoUsuario, usuarioRequest.pontoColetaId()));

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
        usuario.setPontoColeta(buscarPontoDoOperador(tipoUsuario, usuarioRequest.pontoColetaId()));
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

    private PontoColeta buscarPontoDoOperador(TipoUsuario tipoUsuario, Long pontoColetaId) {
        if (tipoUsuario != TipoUsuario.OPERADOR) {
            return null;
        }
        if (pontoColetaId == null) {
            throw new BusinessConflictException("Informe o ponto de coleta do operador.");
        }
        return pontoColetaRepository.findById(pontoColetaId)
                .orElseThrow(() -> new NotFoundException("Ponto de coleta não encontrado"));
    }

    private boolean excedeLimiteBcrypt(String senha) {
        return senha.getBytes(StandardCharsets.UTF_8).length > 72;
    }

    private Usuario toEntity(UsuarioRequest usuarioRequest) {
        String senha = usuarioRequest.senha();
        if (senha == null || senha.isBlank() || senha.length() < 8) {
            throw new BusinessConflictException("A senha deve ter pelo menos 8 caracteres.");
        }
        if (excedeLimiteBcrypt(senha)) {
            throw new BusinessConflictException("A senha deve ter no máximo 72 bytes em UTF-8.");
        }

        return new Usuario(
                usuarioRequest.nome(),
                usuarioRequest.email(),
                passwordEncoder.encode(senha),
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
                usuario.getDataCadastro(),
                usuario.getPontoColeta() == null ? null : usuario.getPontoColeta().getId()

        );
    }
}
