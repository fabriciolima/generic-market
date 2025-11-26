package com.fabricio.entidade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Entity;

@Entity
public class Produto extends Entidade{//active record pattern

	public Produto() {
    }

    public String descricao;
    public BigDecimal preco;

    public static List<Produto> buscarPordescricao(String descricao) {
        return list("LOWER(descricao) LIKE LOWER(?1) AND deletedAt IS NULL", "%" + descricao + "%");
    }

    public static List<Produto> buscarPorPrecoMenorQue(Double precoMaximo) {
        return list("preco <= ?1 AND deletedAt IS NULL", precoMaximo);
    }

    public static List<Produto> buscarPorPrecoEntre(Double precoMin, Double precoMax) {
        return list("preco BETWEEN ?1 AND ?2 AND deletedAt IS NULL", precoMin, precoMax);
    }

    public static Produto buscarPorIdAtivo(UUID id) {
        return find("id = ?1 AND deletedAt IS NULL", id).firstResult();
    }

    public static List<Produto> listarAtivos() {
        return list("deletedAt IS NULL");
    }

    public static List<Produto> listarAtivosOrdenadosPordescricao() {
        return list("deletedAt IS NULL ORDER BY descricao");
    }

    // Método de negócio para "excluir" logicamente
    public void excluirLogicamente() {
        this.deletedAt = LocalDateTime.now();
        this.persist(); // Salva a alteração
    }

    // Método para restaurar produto excluído
    public void restaurar() {
        this.deletedAt = null;
        this.persist();
    }
}
