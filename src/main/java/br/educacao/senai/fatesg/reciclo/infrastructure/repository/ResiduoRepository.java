package br.educacao.senai.fatesg.reciclo.infrastructure.repository;

import br.educacao.senai.fatesg.reciclo.domain.entity.Residuo;
import br.educacao.senai.fatesg.reciclo.domain.enumeration.StatusResiduo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ResiduoRepository extends JpaRepository<Residuo, Long> {
    List<Residuo> findAllByOrderByDataCadastroDesc();

    List<Residuo> findByUsuario_IdOrderByDataCadastroDesc(Long usuarioId);

    List<Residuo> findByUsuario_IdAndStatusOrderByNomeAsc(Long usuarioId, StatusResiduo status);

    List<Residuo> findByCategoria_IdOrderByNomeAsc(Long categoriaId);

    List<Residuo> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    List<Residuo> findByStatusOrderByDataCadastroDesc(StatusResiduo status);

    Optional<Residuo> findByIdAndUsuario_Id(Long id, Long usuarioId);

    // Chamar dentro da mesma transação que grava o pedido e os itens.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Residuo> findByIdInAndUsuario_IdOrderByIdAsc(Collection<Long> ids, Long usuarioId);
}
