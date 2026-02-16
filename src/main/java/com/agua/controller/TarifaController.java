package com.agua.controller;

import com.agua.model.Faixa;
import com.agua.repository.FaixaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@RequestMapping("/api")
public class TarifaController {

    @Autowired
    private FaixaRepository faixaRepository;

    // Endpoint 1: Calcular tarifa
    @PostMapping("/calcular")
    public Map<String, Object> calcular(@RequestBody Map<String, Object> dados) {
        try {
            System.out.println("=== CALCULANDO TARIFA ===");

            // 1. PEGAR DADOS DO REQUEST
            String categoria = (String) dados.get("categoria");
            Object consumoObj = dados.get("consumo");

            System.out.println("Categoria recebida: " + categoria);
            System.out.println("Consumo recebido: " + consumoObj);

            // 2. VALIDAR DADOS
            if (categoria == null || categoria.trim().isEmpty()) {
                return Map.of("erro", "Categoria é obrigatória");
            }

            if (consumoObj == null) {
                return Map.of("erro", "Consumo é obrigatório");
            }

            // 3. CONVERTER CONSUMO
            BigDecimal consumo;
            try {
                consumo = new BigDecimal(consumoObj.toString());
                if (consumo.compareTo(BigDecimal.ZERO) <= 0) {
                    return Map.of("erro", "Consumo deve ser maior que zero");
                }
            } catch (Exception e) {
                return Map.of("erro", "Consumo inválido: " + consumoObj);
            }

            // 4. BUSCAR FAIXAS DO BANCO
            List<Faixa> faixas = faixaRepository.findByCategoriaCodigo(categoria.trim().toUpperCase());
            System.out.println("Faixas encontradas: " + faixas.size());

            if (faixas.isEmpty()) {
                return Map.of(
                        "erro", "Categoria não encontrada: " + categoria,
                        "categorias_disponiveis", listarCategorias()
                );
            }

            // 5. VERIFICAR SE PREÇOS NÃO SÃO NULOS
            for (Faixa f : faixas) {
                if (f.getPrecoPorM3() == null) {
                    System.out.println("ERRO: Faixa " + f.getOrdem() + " tem preço NULL!");
                    return Map.of(
                            "erro", "Preço não configurado para faixa " + f.getOrdem(),
                            "categoria", categoria
                    );
                }
            }

            // 6. ORDENAR FAIXAS
            faixas.sort(Comparator.comparingInt(Faixa::getOrdem));

            // 7. CALCULAR
            BigDecimal consumoRestante = consumo;
            BigDecimal valorTotal = BigDecimal.ZERO;
            List<Map<String, Object>> detalhes = new ArrayList<>();

            for (Faixa faixa : faixas) {
                // Calcular consumo nesta faixa
                BigDecimal consumoNaFaixa;
                if (faixa.getMaxConsumo() == null) {
                    // Última faixa
                    consumoNaFaixa = consumoRestante;
                } else {
                    BigDecimal tamanhoFaixa = BigDecimal.valueOf(faixa.getMaxConsumo() - faixa.getMinConsumo());
                    if (consumoRestante.compareTo(tamanhoFaixa) > 0) {
                        consumoNaFaixa = tamanhoFaixa;
                    } else {
                        consumoNaFaixa = consumoRestante;
                    }
                }

                // Calcular valor da faixa
                BigDecimal valorFaixa = consumoNaFaixa.multiply(faixa.getPrecoPorM3());

                if (faixa.getTarifaFixa() != null) {
                    valorFaixa = valorFaixa.add(faixa.getTarifaFixa());
                }

                valorTotal = valorTotal.add(valorFaixa);
                consumoRestante = consumoRestante.subtract(consumoNaFaixa);

                // Detalhe para resposta
                Map<String, Object> detalhe = new HashMap<>();
                detalhe.put("faixa", faixa.getMinConsumo() + "-" +
                        (faixa.getMaxConsumo() != null ? faixa.getMaxConsumo() : "+"));
                detalhe.put("consumo", consumoNaFaixa.setScale(2, RoundingMode.HALF_UP));
                detalhe.put("preco", faixa.getPrecoPorM3());
                detalhe.put("valor", valorFaixa.setScale(2, RoundingMode.HALF_UP));
                detalhes.add(detalhe);

                if (consumoRestante.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }
            }

            // 8. PREPARAR RESPOSTA
            Map<String, Object> resultado = new HashMap<>();
            resultado.put("categoria", categoria);
            resultado.put("consumo", consumo);
            resultado.put("valorTotal", valorTotal.setScale(2, RoundingMode.HALF_UP));
            resultado.put("detalhes", detalhes);

            System.out.println("Cálculo concluído! Total: R$ " + valorTotal);

            return resultado;

        } catch (Exception e) {
            e.printStackTrace();
            return Map.of(
                    "erro", "Erro interno: " + e.getMessage(),
                    "tipo", e.getClass().getSimpleName()
            );
        }
    }

    // Método auxiliar para cálculo
    private BigDecimal calcularConsumoNaFaixa(BigDecimal consumoRestante,
                                              Integer min, Integer max) {
        BigDecimal minBD = BigDecimal.valueOf(min);

        if (max == null) {
            // Última faixa (sem limite)
            return consumoRestante;
        }

        BigDecimal maxBD = BigDecimal.valueOf(max);
        BigDecimal tamanhoFaixa = maxBD.subtract(minBD);

        // Menor entre: consumoRestante e tamanhoDaFaixa
        if (consumoRestante.compareTo(tamanhoFaixa) > 0) {
            return tamanhoFaixa;
        } else {
            return consumoRestante;
        }
    }

    @GetMapping("/teste")
    public String teste() {
        return "API de Tarifa de Água está funcionando!";
    }

    // Endpoint 2: Listar categorias disponíveis
    @GetMapping("/categorias")
    public List<String> listarCategorias() {
        // Busca códigos únicos das categorias
        List<Faixa> todasFaixas = faixaRepository.findAll();
        Set<String> categorias = new HashSet<>();

        for (Faixa faixa : todasFaixas) {
            categorias.add(faixa.getCategoria().getCodigo());
        }

        return new ArrayList<>(categorias);
    }
}