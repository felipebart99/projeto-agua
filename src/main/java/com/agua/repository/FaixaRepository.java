package com.agua.repository;

import com.agua.model.Faixa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FaixaRepository extends JpaRepository<Faixa, Long> {
    List<Faixa> findByCategoriaCodigo(String codigo);
}