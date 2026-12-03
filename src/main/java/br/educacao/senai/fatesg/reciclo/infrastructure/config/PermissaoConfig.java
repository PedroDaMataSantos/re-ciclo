package br.educacao.senai.fatesg.reciclo.infrastructure.config;

import br.educacao.senai.fatesg.reciclo.application.dto.request.LoginRequest;
import br.educacao.senai.fatesg.reciclo.application.dto.response.UsuarioResponse;
import br.educacao.senai.fatesg.reciclo.application.service.UsuarioService;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Configuration
public class PermissaoConfig implements WebMvcConfigurer, HandlerInterceptor {
    public static final String USUARIO = "usuarioAutenticado";
    private final UsuarioService usuarioService;

    public PermissaoConfig(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).addPathPatterns(
                "/reciclo/categoria", "/reciclo/categoria/**",
                "/reciclo/ponto-coleta", "/reciclo/ponto-coleta/**",
                "/reciclo/residuo", "/reciclo/residuo/**",
                "/reciclo/solicitacao", "/reciclo/solicitacao/**",
                "/reciclo/item-solicitacao", "/reciclo/item-solicitacao/**",
                "/reciclo/historico-status", "/reciclo/historico-status/**",
                "/reciclo/usuario", "/reciclo/usuario/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String rota = String.valueOf(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
        String metodo = request.getMethod();
        boolean rotaUsuario = rota.equals("/reciclo/usuario") || rota.startsWith("/reciclo/usuario/");
        if (("POST".equals(metodo) && (rota.equals("/reciclo/usuario") || rota.equals("/reciclo/usuario/login")))
                || ("GET".equals(metodo) && rota.startsWith("/reciclo/categoria"))) {
            return true;
        }

        LoginRequest credenciais = lerCredenciais(request.getHeader(HttpHeaders.AUTHORIZATION));
        UsuarioResponse usuario = credenciais == null ? null : usuarioService.login(credenciais).orElse(null);
        if (usuario == null) {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"Re-Ciclo\", charset=\"UTF-8\"");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        boolean gestaoUsuarios = rotaUsuario && !("PUT".equals(metodo) && rota.equals("/reciclo/usuario/{id}"));
        boolean rotaComplementar = rota.startsWith("/reciclo/item-solicitacao") || rota.startsWith("/reciclo/historico-status");
        boolean detalheDoPedido = "GET".equals(metodo) && rota.endsWith("/solicitacao");
        boolean consultaGeral = "GET".equals(metodo) && rota.startsWith("/reciclo/solicitacao")
                && !rota.equals("/reciclo/solicitacao/usuario") && !rota.equals("/reciclo/solicitacao/{id}");
        boolean listaDoOperador = rota.equals("/reciclo/solicitacao") && usuario.tipoUsuario() == TipoUsuario.OPERADOR;
        if ((gestaoUsuarios || (consultaGeral && !listaDoOperador) || (rotaComplementar && !detalheDoPedido))
                && usuario.tipoUsuario() != TipoUsuario.ADMIN) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }

        request.setAttribute(USUARIO, usuario);
        return true;
    }

    private LoginRequest lerCredenciais(String cabecalho) {
        if (cabecalho == null || !cabecalho.regionMatches(true, 0, "Basic ", 0, 6)) {
            return null;
        }
        try {
            String dados = new String(Base64.getDecoder().decode(cabecalho.substring(6)), StandardCharsets.UTF_8);
            int separador = dados.indexOf(':');
            return separador > 0 ? new LoginRequest(dados.substring(0, separador), dados.substring(separador + 1)) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
