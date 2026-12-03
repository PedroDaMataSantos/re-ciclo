package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.request.UsuarioRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.request.LoginRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.service.UsuarioService;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static br.educacao.senai.fatesg.reciclo.infrastructure.config.SessaoConfig.TIPO_USUARIO;
import static br.educacao.senai.fatesg.reciclo.infrastructure.config.SessaoConfig.USUARIO_ID;

@RestController
@RequestMapping("/reciclo/usuario")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse create(@RequestBody UsuarioRequest request) {
        return service.create(request);
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioResponse> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return service.login(request)
                .map(usuario -> {
                    HttpSession anterior = httpRequest.getSession(false);
                    if (anterior != null) {
                        anterior.invalidate();
                    }
                    HttpSession sessao = httpRequest.getSession();
                    sessao.setAttribute(USUARIO_ID, usuario.id());
                    sessao.setAttribute(TIPO_USUARIO, usuario.tipoUsuario());
                    return ResponseEntity.ok(usuario);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @GetMapping("/me")
    public UsuarioResponse meuPerfil(@SessionAttribute(USUARIO_ID) Long usuarioId) {
        return service.findById(usuarioId);
    }

    @PutMapping("/me")
    public UsuarioResponse atualizarMeuPerfil(@SessionAttribute(USUARIO_ID) Long usuarioId,
                                             @RequestBody UsuarioRequest request) {
        return service.update(usuarioId, request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession sessao) {
        sessao.invalidate();
    }

    @PostMapping("/admin")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse createByAdmin(@RequestBody UsuarioRequest request, @RequestParam TipoUsuario tipoUsuario) {
        return service.createByAdmin(request, tipoUsuario);
    }

    @GetMapping
    public List<UsuarioResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public UsuarioResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/email/{email}")
    public UsuarioResponse findByEmail(@PathVariable String email) {
        return service.findByEmail(email);
    }

    @GetMapping("/tipo")
    public List<UsuarioResponse> findByTipoUsuario(@RequestParam TipoUsuario tipoUsuario) {
        return service.findByTipoUsuario(tipoUsuario);
    }

    @GetMapping("/nome")
    public List<UsuarioResponse> findByNome(@RequestParam String nome) {
        return service.findByNome(nome);
    }

    @GetMapping("/telefone")
    public List<UsuarioResponse> findByTelefone(@RequestParam String telefone) {
        return service.findByTelefone(telefone);
    }

    @PutMapping("/{id}")
    public UsuarioResponse update(@PathVariable Long id, @RequestBody UsuarioRequest request) {
        return service.update(id, request);
    }

    @PutMapping("/admin/{id}")
    public UsuarioResponse updateByAdmin(@PathVariable Long id, @RequestBody UsuarioRequest request, @RequestParam TipoUsuario tipoUsuario) {
        return service.updateByAdmin(id, request, tipoUsuario);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
