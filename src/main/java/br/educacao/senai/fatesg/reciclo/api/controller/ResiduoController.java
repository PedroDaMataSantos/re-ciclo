package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.request.ResiduoRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.ResiduoResponse;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.service.ResiduoService;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusResiduo;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static br.educacao.senai.fatesg.reciclo.infrastructure.config.PermissaoConfig.USUARIO;

@RestController
@RequestMapping("/reciclo/residuo")
public class ResiduoController {

    private final ResiduoService service;

    public ResiduoController(ResiduoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResiduoResponse create(@RequestBody ResiduoRequest request, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.create(usuario.id(), request);
    }

    @GetMapping
    public List<ResiduoResponse> findAll(@RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findAll(usuario.tipoUsuario());
    }

    @GetMapping("/{id}")
    public ResiduoResponse findById(@PathVariable Long id, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByIdAndUsuarioId(id, usuario.id());
    }

    @GetMapping("/{id}/usuario")
    public ResiduoResponse findByIdAndUsuarioId(@PathVariable Long id, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByIdAndUsuarioId(id, usuario.id());
    }

    @GetMapping("/usuario")
    public List<ResiduoResponse> findByUsuarioId(@RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByUsuarioId(usuario.id());
    }

    @GetMapping("/usuario-status")
    public List<ResiduoResponse> findByUsuarioIdAndStatus(@RequestParam StatusResiduo status,
                                                        @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByUsuarioIdAndStatus(usuario.id(), status);
    }

    @GetMapping("/categoria")
    public List<ResiduoResponse> findByCategoriaId(@RequestParam Long categoriaId,
                                                 @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByCategoriaId(categoriaId, usuario.tipoUsuario());
    }

    @GetMapping("/nome")
    public List<ResiduoResponse> findByNome(@RequestParam String nome,
                                          @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByNome(nome, usuario.tipoUsuario());
    }

    @GetMapping("/status")
    public List<ResiduoResponse> findByStatus(@RequestParam StatusResiduo status,
                                             @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByStatus(status, usuario.tipoUsuario());
    }

    @PutMapping("/{id}")
    public ResiduoResponse update(@PathVariable Long id, @RequestBody ResiduoRequest request,
                                  @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.update(id, usuario.id(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        service.delete(id, usuario.id());
    }
}
