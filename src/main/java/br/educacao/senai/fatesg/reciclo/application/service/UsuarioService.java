package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.application.dto.UsuarioRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.exception.NotFoundException;
import br.educacao.senai.fatesg.reciclo.domain.entity.Usuario;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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
                .orElseThrow(() -> new NotFoundException("Usuario não encontrado"));;

        usuario.setNome(usuarioRequest.nome());
        usuario.setEmail(usuarioRequest.email());
        usuario.setTipoUsuario(tipoUsuario);
        usuario.setTelefone(usuarioRequest.telefone());

        return toResponse(usuarioRepository.save(usuario));
    }

    public void delete(Long id) {

        if (!usuarioRepository.existsById(id)) {
            throw new NotFoundException("Usuario não encontrado");
        }
        usuarioRepository.deleteById(id);
    }


    private Usuario toEntity(UsuarioRequest usuarioRequest) {
        return new Usuario(
                usuarioRequest.nome(),
                usuarioRequest.email(),
                usuarioRequest.senha(),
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
