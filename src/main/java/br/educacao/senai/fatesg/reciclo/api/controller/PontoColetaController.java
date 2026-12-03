package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.request.PontoColetaRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.PontoColetaResponse;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.service.PontoColetaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static br.educacao.senai.fatesg.reciclo.infrastructure.config.PermissaoConfig.USUARIO;

@RestController
@RequestMapping("/reciclo/ponto-coleta")
public class PontoColetaController {

    private final PontoColetaService service;

    public PontoColetaController(PontoColetaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PontoColetaResponse create(@RequestBody PontoColetaRequest request,
            @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.create(request, usuario.tipoUsuario());
    }

    @GetMapping
    public List<PontoColetaResponse> findAll(@RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findAll(usuario.tipoUsuario());
    }

    @GetMapping("/{id}")
    public PontoColetaResponse findById(@PathVariable Long id,
            @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findById(id, usuario.tipoUsuario());
    }

    @GetMapping("/ativo")
    public List<PontoColetaResponse> findByAtivo(@RequestParam boolean ativo,
            @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByAtivo(ativo, usuario.tipoUsuario());
    }

    @GetMapping("/nome")
    public List<PontoColetaResponse> findByNome(@RequestParam String nome,
            @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByNome(nome, usuario.tipoUsuario());
    }

    @GetMapping("/cidade")
    public List<PontoColetaResponse> findByCidade(@RequestParam String cidade,
            @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByCidade(cidade, usuario.tipoUsuario());
    }

    @GetMapping("/telefone")
    public List<PontoColetaResponse> findByTelefone(@RequestParam String telefone,
            @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findByTelefone(telefone, usuario.tipoUsuario());
    }

    @PutMapping("/{id}")
    public PontoColetaResponse update(@PathVariable Long id, @RequestBody PontoColetaRequest request,
            @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.update(id, request, usuario.tipoUsuario());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,
            @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        service.delete(id, usuario.tipoUsuario());
    }
}
