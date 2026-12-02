package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.response.HistoricoStatusResponse;
import br.educacao.senai.fatesg.reciclo.application.service.HistoricoStatusService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reciclo/historico-status")
public class HistoricoStatusController {

    private final HistoricoStatusService service;

    public HistoricoStatusController(HistoricoStatusService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HistoricoStatusResponse create(
            @RequestParam Long solicitacaoId,
            @RequestParam(required = false) String statusAnterior,
            @RequestParam String statusNovo) {
        return service.create(solicitacaoId, statusAnterior, statusNovo);
    }

    @GetMapping
    public List<HistoricoStatusResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public HistoricoStatusResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/solicitacao")
    public List<HistoricoStatusResponse> findBySolicitacaoId(@RequestParam Long solicitacaoId) {
        return service.findBySolicitacaoId(solicitacaoId);
    }

    @GetMapping("/solicitacao-usuario")
    public List<HistoricoStatusResponse> findBySolicitacaoIdAndUsuarioId(
            @RequestParam Long solicitacaoId,
            @RequestParam Long usuarioId) {
        return service.findBySolicitacaoIdAndUsuarioId(solicitacaoId, usuarioId);
    }

    @GetMapping("/status-novo")
    public List<HistoricoStatusResponse> findByStatusNovo(@RequestParam String statusNovo) {
        return service.findByStatusNovo(statusNovo);
    }

    @GetMapping("/status-anterior")
    public List<HistoricoStatusResponse> findByStatusAnterior(@RequestParam String statusAnterior) {
        return service.findByStatusAnterior(statusAnterior);
    }

    @PutMapping("/{id}")
    public HistoricoStatusResponse update(
            @PathVariable Long id,
            @RequestParam(required = false) String statusAnterior,
            @RequestParam String statusNovo) {
        return service.update(id, statusAnterior, statusNovo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
