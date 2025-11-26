package com.fabricio.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.fabricio.entidade.Produto;
import com.fabricio.service.ProdutoService;

import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/produtos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RunOnVirtualThread
public class ProdutoController {

    @Inject
    ProdutoService produtoService;

    // GET /produtos - Listar todos os produtos ativos
    @GET
    public Response listarTodos() {
        try {
            List<Produto> produtos = produtoService.listarTodos();
            return Response.ok(produtos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao listar produtos: " + e.getMessage())
                    .build();
        }
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@QueryParam("id") UUID id) {
        try {
            Produto produto = produtoService.buscarPorId(id);
            if (produto == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Produto não encontrado")
                        .build();
            }
            return Response.ok(produto).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao buscar produto: " + e.getMessage())
                    .build();
        }
    }

    @GET
    @Path("/buscar-por-descricao")
    public Response buscarPorNome(@QueryParam("descricao") String descricao) {
        try {
            List<Produto> produtos = produtoService.buscarPorDescricao(descricao);
            return Response.ok(produtos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao buscar produtos: " + e.getMessage())
                    .build();
        }
    }

    // GET /produtos/buscar-por-preco?precoMin=xxx&precoMax=xxx - Buscar por faixa de preço
    @GET
    @Path("/buscar-por-preco")
    public Response buscarPorFaixaPreco(
            @QueryParam("precoMin") Double precoMin,
            @QueryParam("precoMax") Double precoMax) {
        try {
            List<Produto> produtos = produtoService.buscarPorFaixaPreco(precoMin, precoMax);
            return Response.ok(produtos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao buscar produtos: " + e.getMessage())
                    .build();
        }
    }

    @POST
    public Response criar(Produto produto) {
        try {
            if (produto.descricao == null || produto.descricao.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Nome é obrigatório")
                        .build();
            }
            if (produto.preco == null || produto.preco.compareTo(BigDecimal.ZERO) < 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Preço deve ser um valor positivo")
                        .build();
            }

            Produto produtoCriado = produtoService.criar(produto);
            return Response.status(Response.Status.CREATED)
                    .entity(produtoCriado)
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao criar produto: " + e.getMessage())
                    .build();
        }
    }

    // PUT /produtos/{id} - Atualizar produto
    @PUT
    @Path("/{id}")
    public Response atualizar(@QueryParam("id") UUID id, Produto produtoAtualizado) {
        try {
            if (!produtoService.existe(id)) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Produto não encontrado")
                        .build();
            }

            Produto produto = produtoService.atualizar(id, produtoAtualizado);
            return Response.ok(produto).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao atualizar produto: " + e.getMessage())
                    .build();
        }
    }

    // DELETE /produtos/{id} - Excluir logicamente
    @DELETE
    @Path("/{id}")
    public Response excluir(@QueryParam("id") UUID id) {
        try {
            boolean excluido = produtoService.excluir(id);
            if (!excluido) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Produto não encontrado")
                        .build();
            }
            return Response.noContent().build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao excluir produto: " + e.getMessage())
                    .build();
        }
    }

    // POST /produtos/{id}/restaurar - Restaurar produto excluído
    @POST
    @Path("/{id}/restaurar")
    public Response restaurar(@QueryParam("id") UUID id) {
        try {
            boolean restaurado = produtoService.restaurar(id);
            if (!restaurado) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Produto não encontrado ou já ativo")
                        .build();
            }
            return Response.ok("Produto restaurado com sucesso").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao restaurar produto: " + e.getMessage())
                    .build();
        }
    }

    // GET /produtos/estatisticas/contagem - Contar produtos ativos
    @GET
    @Path("/estatisticas/contagem")
    public Response contarAtivos() {
        try {
            Long quantidade = produtoService.contarAtivos();
            return Response.ok().entity("{\"quantidade\": " + quantidade + "}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao contar produtos: " + e.getMessage())
                    .build();
        }
    }

    // GET /produtos/admin/excluidos - Listar produtos excluídos (apenas admin)
    @GET
    @Path("/admin/excluidos")
    public Response listarExcluidos() {
        try {
            List<Produto> produtosExcluidos = produtoService.listarExcluidos();
            return Response.ok(produtosExcluidos).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erro ao listar produtos excluídos: " + e.getMessage())
                    .build();
        }
    }
}