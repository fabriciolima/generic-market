package com.fabricio.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.fabricio.entidade.Produto;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ProdutoService {

    // Listar todos os produtos ativos
    public List<Produto> listarTodos() {
        return Produto.listarAtivos();
    }

    // Buscar produto por ID (apenas ativos)
    public Produto buscarPorId(UUID id) {
        return Produto.buscarPorIdAtivo(id);
    }

    public List<Produto> buscarPorDescricao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            return Produto.listarAtivos();
        }
        return Produto.buscarPordescricao(descricao);
    }

    public List<Produto> buscarPorFaixaPreco(Double precoMin, Double precoMax) {
        if (precoMin == null && precoMax == null) {
            return Produto.listarAtivos();
        }
        if (precoMin == null) {
            return Produto.buscarPorPrecoMenorQue(precoMax);
        }
        if (precoMax == null) {
            precoMax = Double.MAX_VALUE;
        }
        return Produto.buscarPorPrecoEntre(precoMin, precoMax);
    }

    // Criar produto
    @Transactional
    public Produto criar(Produto produto) {
        if (produto.preco == null || produto.preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preço deve ser um valor positivo");
        }
        produto.persist();
        return produto;
    }

    // Atualizar produto
    @Transactional
    public Produto atualizar(UUID id, Produto produtoAtualizado) {
        Produto produto = Produto.buscarPorIdAtivo(id);
        if (produto != null) {
            produto.descricao = produtoAtualizado.descricao;
            
            if (produtoAtualizado.preco != null && produtoAtualizado.preco.compareTo(BigDecimal.ZERO) >= 0) {
                produto.preco = produtoAtualizado.preco;
            }
            // O persist é automático no Active Record para entidades gerenciadas
        }
        return produto;
    }

    // Excluir logicamente
    @Transactional
    public boolean excluir(UUID id) {
        Produto produto = Produto.buscarPorIdAtivo(id);
        if (produto != null) {
            produto.excluirLogicamente();
            return true;
        }
        return false;
    }

    // Restaurar produto excluído
    @Transactional
    public boolean restaurar(UUID id) {
        Produto produto = Produto.findById(id);
        if (produto != null && produto.deletedAt != null) {
            produto.restaurar();
            return true;
        }
        return false;
    }

    // Verificar se produto existe (ativo)
    public boolean existe(UUID id) {
        return Produto.buscarPorIdAtivo(id) != null;
    }

    // Buscar produtos excluídos (para admin)
    public List<Produto> listarExcluidos() {
        return Produto.list("deletedAt IS NOT NULL");
    }

    // Contar produtos ativos
    public Long contarAtivos() {
        return Produto.count("deletedAt IS NULL");
    }

    // Contar todos os produtos (incluindo excluídos)
    public Long contarTotal() {
        return Produto.count();
    }
}