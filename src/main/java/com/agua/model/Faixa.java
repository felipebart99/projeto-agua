package com.agua.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "faixa")
public class Faixa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    private Integer minConsumo;     // Ex: 0
    private Integer maxConsumo;     // Ex: 10 (pode ser null)
    private BigDecimal precoPorM3;  // Ex: 5.00
    private BigDecimal tarifaFixa;  // Ex: 20.00
    private Integer ordem;          // 1, 2, 3...

    // Getters e Setters (mínimo)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Integer getMinConsumo() { return minConsumo; }
    public void setMinConsumo(Integer minConsumo) { this.minConsumo = minConsumo; }

    public Integer getMaxConsumo() { return maxConsumo; }
    public void setMaxConsumo(Integer maxConsumo) { this.maxConsumo = maxConsumo; }

    public BigDecimal getPrecoPorM3() { return precoPorM3; }
    public void setPrecoPorM3(BigDecimal precoPorM3) { this.precoPorM3 = precoPorM3; }

    public BigDecimal getTarifaFixa() { return tarifaFixa; }
    public void setTarifaFixa(BigDecimal tarifaFixa) { this.tarifaFixa = tarifaFixa; }

    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }
}