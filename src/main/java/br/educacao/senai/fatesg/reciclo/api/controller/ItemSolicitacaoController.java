package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.response.ItemSolicitacaoResponse;
import br.educacao.senai.fatesg.reciclo.application.service.ItemSolicitacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reciclo/item-solicitacao")
public class ItemSolicitacaoController {

    private final ItemSolicitacaoService service;

    public ItemSolicitacaoController(ItemSolicitacaoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemSolicitacaoResponse create(@RequestParam Long solicitacaoId, @RequestParam Long residuoId) {
        return service.create(solicitacaoId, residuoId);
    }

    @GetMapping
    public List<ItemSolicitacaoResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ItemSolicitacaoResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/solicitacao")
    public List<ItemSolicitacaoResponse> findBySolicitacaoId(@RequestParam Long solicitacaoId) {
        return service.findBySolicitacaoId(solicitacaoId);
    }

    @GetMapping("/residuo")
    public List<ItemSolicitacaoResponse> findByResiduoId(@RequestParam Long residuoId) {
        return service.findByResiduoId(residuoId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
