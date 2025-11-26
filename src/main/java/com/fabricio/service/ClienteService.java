package com.fabricio.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.fabricio.entidade.Cliente;
import com.fabricio.entidade.Pedido;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ClienteService {

    public List<Cliente> listarTodos() {
        return Cliente.findAll().list();
    }

    public Cliente buscarPorId(UUID id) {
        return Cliente.findById(id);
    }

    // Buscar clientes por nome
    public List<Cliente> buscarPorNome(String nome) {
        return Cliente.buscarPorNome(nome);
    }

    // Criar cliente
    @Transactional
    public Cliente criar(Cliente cliente) {
        cliente.persist();
        return cliente;
    }

    // Atualizar cliente
    @Transactional
    public Cliente atualizar(UUID id, Cliente clienteAtualizado) {
        Cliente cliente = Cliente.findById(id);
        if (cliente != null) {
            cliente.nome = clienteAtualizado.nome;
            cliente.email = clienteAtualizado.email;
            // O persist é automático no Active Record
        }
        return cliente;
    }

    // Excluir logicamente
    @Transactional
    public void excluir(UUID id) {
        Cliente cliente = Cliente.findById(id);
        if (cliente != null) {
            cliente.deletedAt = LocalDateTime.now();
            // Exclui logicamente os pedidos também
            if (cliente.listaPedido != null) {
                cliente.listaPedido.forEach(pedido -> 
                    pedido.deletedAt = LocalDateTime.now()
                );
            }
        }
    }

    // Adicionar pedido ao cliente
    @Transactional
    public Pedido adicionarPedido(UUID clienteId, Pedido pedido) {
        Cliente cliente = Cliente.findById(clienteId);
        if (cliente != null) {
            cliente.adicionarPedido(pedido);
            pedido.persist(); // Salva o pedido
        }
        return pedido;
    }

    // Buscar pedidos do cliente
    public List<Pedido> listarPedidos(UUID clienteId) {
        Cliente cliente = Cliente.findById(clienteId);
        return cliente != null ? cliente.listaPedido : List.of();
    }

    // Verificar se email já existe
    public boolean emailExiste(String email) {
        return Cliente.buscarPorEmail(email) != null;
    }

    // Buscar estatísticas
    public Long contarClientesAtivos() {
        return Cliente.count("deletedAt is null");
    }

	public Cliente buscarPorIdComPedidos(UUID id) {
		return Cliente.buscarPorIdComPedidos(id);
	}
}