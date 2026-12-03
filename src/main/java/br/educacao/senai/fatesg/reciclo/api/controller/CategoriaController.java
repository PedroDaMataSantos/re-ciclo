package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.request.CategoriaRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.CategoriaResponse;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.service.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static br.educacao.senai.fatesg.reciclo.infrastructure.config.PermissaoConfig.USUARIO;

@RestController
@RequestMapping("/reciclo/categoria")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse create(@RequestBody CategoriaRequest request, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.create(request, usuario.tipoUsuario());
    }

    @GetMapping
    public List<CategoriaResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CategoriaResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/nome")
    public List<CategoriaResponse> findByNome(@RequestParam String nome) {
        return service.findByNome(nome);
    }

    @PutMapping("/{id}")
    public CategoriaResponse update(@PathVariable Long id, @RequestBody CategoriaRequest request,
                                    @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.update(id, request, usuario.tipoUsuario());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        service.delete(id, usuario.tipoUsuario());
    }
}
