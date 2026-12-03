package br.educacao.senai.fatesg.reciclo.api.controller;

import br.educacao.senai.fatesg.reciclo.application.dto.request.SolicitacaoRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.SolicitacaoResponse;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.service.SolicitacaoService;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoSolicitacao;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import static br.educacao.senai.fatesg.reciclo.infrastructure.config.PermissaoConfig.USUARIO;

@RestController
@RequestMapping("/reciclo/solicitacao")
public class SolicitacaoController {

    private final SolicitacaoService service;

    public SolicitacaoController(SolicitacaoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoResponse create(@RequestBody SolicitacaoRequest request, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.create(usuario, request);
    }

    @GetMapping
    public List<SolicitacaoResponse> findAll(@RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findAll(usuario);
    }

    @GetMapping("/{id}")
    public SolicitacaoResponse findById(@PathVariable Long id, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.findById(id, usuario);
    }

    @GetMapping("/usuario")
    public List<SolicitacaoResponse> findByUsuarioId(@RequestAttribute(USUARIO) UsuarioResponse usuario) {
        if (usuario.tipoUsuario() == TipoUsuario.OPERADOR) {
            return service.findAll(usuario);
        }
        return service.findByUsuarioId(usuario.id());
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
    public SolicitacaoResponse update(@PathVariable Long id, @RequestBody SolicitacaoRequest request,
                                      @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.update(id, request, usuario);
    }

    @PostMapping("/{id}/agendar")
    public SolicitacaoResponse agendar(@PathVariable Long id,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataAgendada,
                                       @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.agendar(id, dataAgendada, usuario);
    }

    @PostMapping("/{id}/concluir")
    public SolicitacaoResponse concluir(@PathVariable Long id, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.concluir(id, usuario);
    }

    @PostMapping("/{id}/cancelar")
    public SolicitacaoResponse cancelar(@PathVariable Long id, @RequestAttribute(USUARIO) UsuarioResponse usuario) {
        return service.cancelar(id, usuario);
    }
}
