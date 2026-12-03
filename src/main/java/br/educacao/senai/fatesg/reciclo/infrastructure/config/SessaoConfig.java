package br.educacao.senai.fatesg.reciclo.infrastructure.config;

import br.educacao.senai.fatesg.reciclo.domain.enumeration.TipoUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SessaoConfig implements WebMvcConfigurer {
    public static final String USUARIO_ID = "usuarioId";
    public static final String TIPO_USUARIO = "tipoUsuario";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                String caminho = String.valueOf(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
                boolean rotaPublica = "POST".equals(request.getMethod())
                        && (caminho.equals("/reciclo/usuario") || caminho.equals("/reciclo/usuario/login"));
                if (rotaPublica) {
                    return true;
                }

                var sessao = request.getSession(false);
                if (sessao == null || sessao.getAttribute(USUARIO_ID) == null) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return false;
                }

                boolean gestaoUsuarios = (caminho.equals("/reciclo/usuario") || caminho.startsWith("/reciclo/usuario/"))
                        && !caminho.equals("/reciclo/usuario/me") && !caminho.equals("/reciclo/usuario/logout");
                if (gestaoUsuarios && sessao.getAttribute(TIPO_USUARIO) != TipoUsuario.ADMIN) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return false;
                }
                return true;
            }
        }).addPathPatterns("/reciclo/**");
    }
}
