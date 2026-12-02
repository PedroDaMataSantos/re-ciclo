package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.request.ResiduoRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.ResiduoResponse;
import br.educacao.senai.fatesg.reciclo.application.service.ResiduoService;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusResiduo;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reciclo/residuo")
public class ResiduoController {

    private final ResiduoService service;

    public ResiduoController(ResiduoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResiduoResponse create(@RequestParam Long usuarioId, @RequestBody ResiduoRequest request) {
        return service.create(usuarioId, request);
    }

    @GetMapping
    public List<ResiduoResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResiduoResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/usuario")
    public ResiduoResponse findByIdAndUsuarioId(@PathVariable Long id, @RequestParam Long usuarioId) {
        return service.findByIdAndUsuarioId(id, usuarioId);
    }

    @GetMapping("/usuario")
    public List<ResiduoResponse> findByUsuarioId(@RequestParam Long usuarioId) {
        return service.findByUsuarioId(usuarioId);
    }

    @GetMapping("/usuario-status")
    public List<ResiduoResponse> findByUsuarioIdAndStatus(@RequestParam Long usuarioId, @RequestParam StatusResiduo status) {
        return service.findByUsuarioIdAndStatus(usuarioId, status);
    }

    @GetMapping("/categoria")
    public List<ResiduoResponse> findByCategoriaId(@RequestParam Long categoriaId) {
        return service.findByCategoriaId(categoriaId);
    }

    @GetMapping("/nome")
    public List<ResiduoResponse> findByNome(@RequestParam String nome) {
        return service.findByNome(nome);
    }

    @GetMapping("/status")
    public List<ResiduoResponse> findByStatus(@RequestParam StatusResiduo status) {
        return service.findByStatus(status);
    }

    @PutMapping("/{id}")
    public ResiduoResponse update(@PathVariable Long id, @RequestBody ResiduoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
