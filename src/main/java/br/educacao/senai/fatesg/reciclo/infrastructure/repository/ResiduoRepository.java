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
    List<Residuo> findByUsuario_IdOrderByDataCadastroDesc(Integer usuarioId);

    List<Residuo> findByUsuario_IdAndStatusOrderByNomeAsc(Integer usuarioId, StatusResiduo status);

    Optional<Residuo> findByIdAndUsuario_Id(Long id, Integer usuarioId);

    // Chamar dentro da mesma transação que grava o pedido e os itens.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Residuo> findByIdInAndUsuario_IdOrderByIdAsc(Collection<Long> ids, Integer usuarioId);
}
