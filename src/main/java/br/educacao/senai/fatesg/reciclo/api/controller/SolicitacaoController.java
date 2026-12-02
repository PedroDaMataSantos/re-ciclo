package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.request.SolicitacaoRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.SolicitacaoResponse;
import br.educacao.senai.fatesg.reciclo.application.service.SolicitacaoService;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoSolicitacao;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reciclo/solicitacao")
public class SolicitacaoController {

    private final SolicitacaoService service;

    public SolicitacaoController(SolicitacaoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoResponse create(@RequestParam Long usuarioId, @RequestBody SolicitacaoRequest request) {
        return service.create(usuarioId, request);
    }

    @GetMapping
    public List<SolicitacaoResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public SolicitacaoResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/usuario")
    public List<SolicitacaoResponse> findByUsuarioId(@RequestParam Long usuarioId) {
        return service.findByUsuarioId(usuarioId);
    }

    @GetMapping("/ponto-coleta")
    public List<SolicitacaoResponse> findByPontoColetaId(@RequestParam Long pontoColetaId) {
        return service.findByPontoColetaId(pontoColetaId);
    }

    @GetMapping("/status")
    public List<SolicitacaoResponse> findByStatus(@RequestParam StatusSolicitacao status) {
        return service.findByStatus(status);
    }

    @GetMapping("/tipo")
    public List<SolicitacaoResponse> findByTipoSolicitacao(@RequestParam TipoSolicitacao tipoSolicitacao) {
        return service.findByTipoSolicitacao(tipoSolicitacao);
    }

    @GetMapping("/data-agendada")
    public List<SolicitacaoResponse> findByDataAgendada(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataAgendada) {
        return service.findByDataAgendada(dataAgendada);
    }

    @GetMapping("/data-agendada/periodo")
    public List<SolicitacaoResponse> findByDataAgendadaBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return service.findByDataAgendadaBetween(inicio, fim);
    }

    @GetMapping("/ponto-coleta-status")
    public List<SolicitacaoResponse> findByPontoColetaIdAndStatus(
            @RequestParam Long pontoColetaId,
            @RequestParam StatusSolicitacao status) {
        return service.findByPontoColetaIdAndStatus(pontoColetaId, status);
    }

    @PutMapping("/{id}")
    public SolicitacaoResponse update(@PathVariable Long id, @RequestBody SolicitacaoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
