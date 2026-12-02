package br.educacao.senai.fatesg.reciclo.application.service;

import br.educacao.senai.fatesg.reciclo.infrastructure.repository.CategoriaRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.ResiduoRepository;
import br.educacao.senai.fatesg.reciclo.infrastructure.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ResiduoService {
    private final ResiduoRepository residuoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;

    public ResiduoService(ResiduoRepository residuoRepository,
                              UsuarioRepository usuarioRepository,
                              CategoriaRepository categoriaRepository) {
        this.residuoRepository = residuoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
    }
}
