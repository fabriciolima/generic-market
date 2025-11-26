package com.fabricio.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.fabricio.dominio.StatusPedido;
import com.fabricio.entidade.Cliente;
import com.fabricio.entidade.ItemPedido;
import com.fabricio.entidade.Pedido;
import com.fabricio.entidade.Produto;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PedidoService {

    // Listar todos os pedidos ativos
    public List<Pedido> listarTodos() {
        return Pedido.listarAtivos();
    }

    // Buscar pedido por ID com itens
    public Pedido buscarPorId(UUID id) {
    	return Pedido.findById(id);
//        return Pedido.buscarPorIdComItens(id);
    }

    // Buscar pedidos por cliente
    public List<Pedido> buscarPorCliente(String clienteId) {
        return Pedido.buscarPorCliente(clienteId);
    }

    // Buscar pedidos por status
    public List<Pedido> buscarPorStatus(StatusPedido status) {
        return Pedido.buscarPorStatus(status);
    }

    // Criar pedido
    @Transactional
    public Pedido criar(Pedido pedido, Cliente cliente) {
        pedido.cliente = cliente;
        pedido.status = StatusPedido.ABERTO;
        pedido.persist();
        return pedido;
    }

    // Adicionar item ao pedido
    @Transactional
    public ItemPedido adicionarItem(UUID pedidoId, UUID produtoId, Integer quantidade) {
        Pedido pedido = Pedido.buscarPorIdComItens(pedidoId);
        Produto produto = Produto.buscarPorIdAtivo(produtoId);

        if (pedido == null) {
            throw new IllegalArgumentException("Pedido não encontrado");
        }
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }
        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }

        // Verificar se o item já existe no pedido
        ItemPedido itemExistente = pedido.listaItemPedido.stream()
                .filter(item -> item.produto.id.equals(produtoId) && item.deletedAt == null)
                .findFirst()
                .orElse(null);

        if (itemExistente != null) {
            // Atualiza quantidade do item existente
            itemExistente.atualizarQuantidade(itemExistente.quantidade + quantidade);
            return itemExistente;
        } else {
            // Cria novo item
            ItemPedido novoItem = new ItemPedido(produto, quantidade);
            novoItem.pedido = pedido;
            novoItem.persist();
            pedido.listaItemPedido.add(novoItem);
            return novoItem;
        }
    }

    // Remover item do pedido (soft delete)
    @Transactional
    public boolean removerItem(UUID pedidoId, Integer itemId) {
        Pedido pedido = Pedido.buscarPorIdComItens(pedidoId);
        if (pedido != null) {
            ItemPedido item = pedido.listaItemPedido.stream()
                    .filter(i -> i.id.equals(itemId) && i.deletedAt == null)
                    .findFirst()
                    .orElse(null);

            if (item != null) {
                item.excluirLogicamente();
                return true;
            }
        }
        return false;
    }

    // Atualizar quantidade do item
    @Transactional
    public ItemPedido atualizarQuantidadeItem(UUID pedidoId, Integer itemId, Integer novaQuantidade) {
        Pedido pedido = Pedido.buscarPorIdComItens(pedidoId);
        if (pedido != null) {
            ItemPedido item = pedido.listaItemPedido.stream()
                    .filter(i -> i.id.equals(itemId) && i.deletedAt == null)
                    .findFirst()
                    .orElse(null);

            if (item != null && novaQuantidade != null && novaQuantidade > 0) {
                item.atualizarQuantidade(novaQuantidade);
                return item;
            }
        }
        return null;
    }

    // Finalizar pedido
    @Transactional
    public Pedido finalizarPedido(UUID pedidoId) {
        Pedido pedido = Pedido.buscarPorIdComItens(pedidoId);
        if (pedido != null && pedido.status == StatusPedido.ABERTO) {
            if (pedido.listaItemPedido.isEmpty()) {
                throw new IllegalArgumentException("Pedido não pode ser finalizado sem itens");
            }
            pedido.finalizar();
            return pedido;
        }
        throw new IllegalArgumentException("Pedido não encontrado ou não está aberto");
    }

    // Cancelar pedido
    @Transactional
    public Pedido cancelarPedido(UUID pedidoId) {
        Pedido pedido = Pedido.buscarPorIdComItens(pedidoId);
        if (pedido != null && (pedido.status == StatusPedido.ABERTO || pedido.status == StatusPedido.FINALIZADO)) {
            pedido.cancelar();
            return pedido;
        }
        throw new IllegalArgumentException("Pedido não encontrado ou não pode ser cancelado");
    }

    // Calcular total do pedido
    public BigDecimal calcularTotalPedido(UUID pedidoId) {
        Pedido pedido = Pedido.buscarPorIdComItens(pedidoId);
        return pedido != null ? pedido.calcularTotal() : BigDecimal.ZERO;
    }

    // Excluir pedido logicamente
    @Transactional
    public boolean excluirPedido(UUID pedidoId) {
        Pedido pedido = Pedido.findById(pedidoId);
        if (pedido != null && pedido.deletedAt == null) {
            pedido.excluirLogicamente();
            // Exclui logicamente todos os itens
            pedido.listaItemPedido.forEach(ItemPedido::excluirLogicamente);
            return true;
        }
        return false;
    }

    // Buscar itens de um pedido
    public List<ItemPedido> buscarItensDoPedido(UUID pedidoId) {
        return ItemPedido.buscarPorPedido(pedidoId);
    }

    // Contar pedidos por status
    public Long contarPorStatus(StatusPedido status) {
        return Pedido.count("status = ?1 AND deletedAt IS NULL", status);
    }
}