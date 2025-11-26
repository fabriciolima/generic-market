package com.fabricio.entidade;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.Filter;

import com.fabricio.dominio.StatusPedido;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedido")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Pedido extends Entidade {

    public Pedido() {
    }

    public Pedido(Cliente cliente, String observacao) {
        this.cliente = cliente;
        this.observacao = observacao;
        this.status = StatusPedido.ABERTO;
    }

    @Column(name = "observacao")
    public String observacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    public StatusPedido status;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
//    @JsonBackReference
    public Cliente cliente;

    @OneToMany(
        orphanRemoval = true, 
        mappedBy = "pedido", 
        cascade = CascadeType.ALL
    )
    @Filter(name = "itemNaoExcluidoFilter")
    @JsonManagedReference
    public List<ItemPedido> listaItemPedido = new ArrayList<>();

    // Métodos de negócio
    public void adicionarItem(Produto produto, Integer quantidade) {
        ItemPedido item = new ItemPedido(produto, quantidade);
        item.pedido = this;
        this.listaItemPedido.add(item);
    }

    public void removerItem(ItemPedido item) {
        item.excluirLogicamente();
        this.listaItemPedido.remove(item);
    }

    public BigDecimal calcularTotal() {
        return listaItemPedido.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void finalizar() {
        this.status = StatusPedido.FINALIZADO;
    }

    public void cancelar() {
        this.status = StatusPedido.CANCELADO;
        // Exclui logicamente todos os itens
        this.listaItemPedido.forEach(ItemPedido::excluirLogicamente);
    }

    // Métodos estáticos do Active Record
    public static List<Pedido> buscarPorCliente(String clienteId) {
        return list("cliente.id = ?1 AND deletedAt IS NULL", UUID.fromString(clienteId));
    }

    public static List<Pedido> buscarPorStatus(StatusPedido status) {
        return list("status = ?1 AND deletedAt IS NULL", status);
    }

    public static Pedido buscarPorIdComItens(UUID pedidoId) {
        return find("""
            SELECT DISTINCT p FROM Pedido p 
            LEFT JOIN FETCH p.listaItemPedido i 
            LEFT JOIN FETCH i.produto 
            WHERE p.id = ?1 
            AND p.deletedAt IS NULL
            """, pedidoId).firstResult();
    }

    public static List<Pedido> listarAtivos() {
        return list("deletedAt IS NULL ORDER BY createdAt DESC");
    }

	public void excluirLogicamente() {
		deletedAt = LocalDateTime.now();
	}
}

