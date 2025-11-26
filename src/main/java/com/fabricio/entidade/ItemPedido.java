package com.fabricio.entidade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "item_pedido")
public class ItemPedido extends Entidade {

	public ItemPedido() {
	}

    public ItemPedido(Produto produto, Integer quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = produto.preco;
    }

	@Column(name = "quantidade", nullable = false)
	public Integer quantidade;

	@Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
	public BigDecimal precoUnitario;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "produto_id", nullable = false)
	public Produto produto;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "pedido_id", nullable = false)
	@JsonBackReference
	public Pedido pedido;

	// Métodos de negócio
	public BigDecimal calcularSubtotal() {
		if (precoUnitario == null || quantidade == null) {
			return BigDecimal.ZERO;
		}
		return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
	}

	public void atualizarQuantidade(Integer novaQuantidade) {
		if (novaQuantidade != null && novaQuantidade > 0) {
			this.quantidade = novaQuantidade;
		}
	}

	// Métodos estáticos
	public static List<ItemPedido> buscarPorPedido(UUID pedidoId) {
		return list("pedido.id = ?1 AND deletedAt IS NULL", pedidoId);
	}

	public static List<ItemPedido> buscarPorProduto(Integer produtoId) {
		return list("produto.id = ?1 AND deletedAt IS NULL", produtoId);
	}

	public void excluirLogicamente() {
		deletedAt = LocalDateTime.now();
	}
}