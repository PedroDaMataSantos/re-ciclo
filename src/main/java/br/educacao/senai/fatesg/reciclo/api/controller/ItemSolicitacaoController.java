package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.response.ItemSolicitacaoResponse;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.service.ItemSolicitacaoService;
import br.educacao.senai.fatesg.reciclo.application.service.SolicitacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static br.educacao.senai.fatesg.reciclo.infrastructure.config.PermissaoConfig.USUARIO;

@RestController
@RequestMapping("/reciclo/item-solicitacao")
public class ItemSolicitacaoController {

    private final ItemSolicitacaoService service;
    private final SolicitacaoService solicitacaoService;

    public ItemSolicitacaoController(ItemSolicitacaoService service, SolicitacaoService solicitacaoService) {
        this.service = service;
        this.solicitacaoService = solicitacaoService;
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
    public List<ItemSolicitacaoResponse> findBySolicitacaoId(@RequestParam Long solicitacaoId,
                                                                 @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        solicitacaoService.verificarAcesso(solicitacaoId, usuario);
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
