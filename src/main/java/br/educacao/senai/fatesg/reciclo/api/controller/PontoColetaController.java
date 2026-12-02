package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.request.PontoColetaRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.PontoColetaResponse;
import br.educacao.senai.fatesg.reciclo.application.service.PontoColetaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reciclo/ponto-coleta")
public class PontoColetaController {

    private final PontoColetaService service;

    public PontoColetaController(PontoColetaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PontoColetaResponse create(@RequestBody PontoColetaRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<PontoColetaResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public PontoColetaResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/ativo")
    public List<PontoColetaResponse> findByAtivo(@RequestParam boolean ativo) {
        return service.findByAtivo(ativo);
    }

    @GetMapping("/nome")
    public List<PontoColetaResponse> findByNome(@RequestParam String nome) {
        return service.findByNome(nome);
    }

    @GetMapping("/cidade")
    public List<PontoColetaResponse> findByCidade(@RequestParam String cidade) {
        return service.findByCidade(cidade);
    }

    @GetMapping("/telefone")
    public List<PontoColetaResponse> findByTelefone(@RequestParam String telefone) {
        return service.findByTelefone(telefone);
    }

    @PutMapping("/{id}")
    public PontoColetaResponse update(@PathVariable Long id, @RequestBody PontoColetaRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
