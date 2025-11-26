package com.fabricio.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fabricio.dominio.StatusPedido;
import com.fabricio.entidade.Cliente;
import com.fabricio.entidade.ItemPedido;
import com.fabricio.entidade.Pedido;
import com.fabricio.service.PedidoService;

import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RunOnVirtualThread
public class PedidoController {

	@Inject
	PedidoService pedidoService;

	@GET
	public Response listarTodos() {
		try {
			List<Pedido> pedidos = pedidoService.listarTodos();
			return Response.ok(pedidos).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao listar pedidos: " + e.getMessage()).build();
		}
	}

	@GET
	@Path("/{id}")
	public Response buscarPorId(@PathParam("id") UUID id) {
		try {
			Pedido pedido = pedidoService.buscarPorId(id);
			if (pedido == null) {
				return Response.status(Response.Status.NOT_FOUND).entity("Pedido não encontrado").build();
			}
			return Response.ok(pedido).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao buscar pedido: " + e.getMessage()).build();
		}
	}

	@GET
	@Path("/cliente/{clienteId}")
	public Response buscarPorCliente(@PathParam("clienteId") String clienteId) {
		try {
			List<Pedido> pedidos = pedidoService.buscarPorCliente(clienteId);
			return Response.ok(pedidos).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao buscar pedidos do cliente: " + e.getMessage()).build();
		}
	}

	@GET
	@Path("/status/{status}")
	public Response buscarPorStatus(@PathParam("status") String status) {
		try {
			StatusPedido statusPedido = StatusPedido.valueOf(status.toUpperCase());
			List<Pedido> pedidos = pedidoService.buscarPorStatus(statusPedido);
			return Response.ok(pedidos).build();
		} catch (IllegalArgumentException e) {
			return Response.status(Response.Status.BAD_REQUEST)
					.entity("Status inválido. Use: ABERTO, FINALIZADO ou CANCELADO").build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao buscar pedidos: " + e.getMessage()).build();
		}
	}

	@POST
	public Response criar(Map<String, Object> dados) {
		try {
			UUID clienteId = UUID.fromString((String) dados.get("clienteId"));
			String observacao = (String) dados.get("observacao");

			if (clienteId == null) {
				return Response.status(Response.Status.BAD_REQUEST).entity("clienteId é obrigatório").build();
			}

			Cliente cliente = Cliente.findById(clienteId);
			if (cliente == null) {
				return Response.status(Response.Status.NOT_FOUND).entity("Cliente não encontrado").build();
			}

			Pedido pedido = new Pedido();
			pedido.observacao = observacao;
			Pedido pedidoCriado = pedidoService.criar(pedido, cliente);

			return Response.status(Response.Status.CREATED).entity(pedidoCriado).build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao criar pedido: " + e.getMessage()).build();
		}
	}

	// POST /pedidos/{id}/itens - Adicionar item ao pedido
	@POST
	@Path("/{id}/itens")
	public Response adicionarItem(@PathParam("id") UUID pedidoId, Map<String, Object> dados) {
		try {
			UUID produtoId = UUID.fromString((String) dados.get("produtoId"));
			Integer quantidade = (Integer) dados.get("quantidade");

			if (produtoId == null || quantidade == null) {
				return Response.status(Response.Status.BAD_REQUEST).entity("produtoId e quantidade são obrigatórios")
						.build();
			}

			if (quantidade <= 0) {
				return Response.status(Response.Status.BAD_REQUEST).entity("Quantidade deve ser maior que zero")
						.build();
			}

			ItemPedido item = pedidoService.adicionarItem(pedidoId, produtoId, quantidade);
			return Response.status(Response.Status.CREATED).entity(item).build();
		} catch (IllegalArgumentException e) {
			return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao adicionar item: " + e.getMessage()).build();
		}
	}

	// PUT /pedidos/{id}/itens/{itemId} - Atualizar quantidade do item
	@PUT
	@Path("/{id}/itens/{itemId}")
	public Response atualizarQuantidadeItem(@PathParam("id") UUID pedidoId, @PathParam("itemId") Integer itemId,
			Map<String, Integer> dados) {
		try {
			Integer novaQuantidade = dados.get("quantidade");

			if (novaQuantidade == null || novaQuantidade <= 0) {
				return Response.status(Response.Status.BAD_REQUEST).entity("Quantidade deve ser maior que zero")
						.build();
			}

			ItemPedido item = pedidoService.atualizarQuantidadeItem(pedidoId, itemId, novaQuantidade);
			if (item == null) {
				return Response.status(Response.Status.NOT_FOUND).entity("Item não encontrado").build();
			}

			return Response.ok(item).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao atualizar item: " + e.getMessage()).build();
		}
	}

	// DELETE /pedidos/{id}/itens/{itemId} - Remover item do pedido
	@DELETE
	@Path("/{id}/itens/{itemId}")
	public Response removerItem(@PathParam("id") UUID pedidoId, @PathParam("itemId") Integer itemId) {
		try {
			boolean removido = pedidoService.removerItem(pedidoId, itemId);
			if (!removido) {
				return Response.status(Response.Status.NOT_FOUND).entity("Item não encontrado").build();
			}
			return Response.noContent().build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao remover item: " + e.getMessage()).build();
		}
	}

	// POST /pedidos/{id}/finalizar - Finalizar pedido
	@POST
	@Path("/{id}/finalizar")
	public Response finalizarPedido(@PathParam("id") UUID pedidoId) {
		try {
			Pedido pedido = pedidoService.finalizarPedido(pedidoId);
			return Response.ok(pedido).build();
		} catch (IllegalArgumentException e) {
			return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao finalizar pedido: " + e.getMessage()).build();
		}
	}

	// POST /pedidos/{id}/cancelar - Cancelar pedido
	@POST
	@Path("/{id}/cancelar")
	public Response cancelarPedido(@PathParam("id") UUID pedidoId) {
		try {
			Pedido pedido = pedidoService.cancelarPedido(pedidoId);
			return Response.ok(pedido).build();
		} catch (IllegalArgumentException e) {
			return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao cancelar pedido: " + e.getMessage()).build();
		}
	}

	// GET /pedidos/{id}/total - Calcular total do pedido
	@GET
	@Path("/{id}/total")
	public Response calcularTotal(@PathParam("id") UUID pedidoId) {
		try {
			BigDecimal total = pedidoService.calcularTotalPedido(pedidoId);
			return Response.ok().entity("{\"total\": " + total + "}").build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao calcular total: " + e.getMessage()).build();
		}
	}

	// GET /pedidos/{id}/itens - Listar itens do pedido
	@GET
	@Path("/{id}/itens")
	public Response listarItens(@PathParam("id") UUID pedidoId) {
		try {
			List<ItemPedido> itens = pedidoService.buscarItensDoPedido(pedidoId);
			return Response.ok(itens).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao listar itens: " + e.getMessage()).build();
		}
	}

	// DELETE /pedidos/{id} - Excluir pedido logicamente
	@DELETE
	@Path("/{id}")
	public Response excluirPedido(@PathParam("id") UUID pedidoId) {
		try {
			boolean excluido = pedidoService.excluirPedido(pedidoId);
			if (!excluido) {
				return Response.status(Response.Status.NOT_FOUND).entity("Pedido não encontrado").build();
			}
			return Response.noContent().build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao excluir pedido: " + e.getMessage()).build();
		}
	}

	// GET /pedidos/estatisticas/contagem-por-status - Contar pedidos por status
	@GET
	@Path("/estatisticas/contagem-por-status")
	public Response contarPorStatus() {
		try {
			Map<String, Long> estatisticas = Map.of("ABERTO", pedidoService.contarPorStatus(StatusPedido.ABERTO),
					"FINALIZADO", pedidoService.contarPorStatus(StatusPedido.FINALIZADO), "CANCELADO",
					pedidoService.contarPorStatus(StatusPedido.CANCELADO));
			return Response.ok(estatisticas).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao obter estatísticas: " + e.getMessage()).build();
		}
	}
}