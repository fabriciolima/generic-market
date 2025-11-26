package com.fabricio.controller;

import java.util.List;
import java.util.UUID;

import org.jboss.resteasy.reactive.RestResponse;

import com.fabricio.entidade.Cliente;
import com.fabricio.entidade.Pedido;
import com.fabricio.service.ClienteService;

import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RunOnVirtualThread
public class ClienteController {

	@Inject
	ClienteService clienteService;

	@GET
	public Response listarTodos() {
		try {
			List<Cliente> clientes = clienteService.listarTodos();
			return Response.ok(clientes).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao listar clientes: " + e.getMessage()).build();
		}
	}

	@GET
	@Path("/{id}")
	public Response buscarPorId(@PathParam("id") UUID id) {
		try {
			Cliente cliente = clienteService.buscarPorId(id);
			if (cliente == null) {
				return Response.status(Response.Status.NOT_FOUND).entity("Cliente não encontrado").build();
			}
			return Response.ok(cliente).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao buscar cliente: " + e.getMessage()).build();
		}
	}

	@GET
	@Path("/buscar-por-nome")
	public Response buscarPorNome(@QueryParam("nome") String nome) {
		try {
			if (nome == null || nome.trim().isEmpty()) {
				return Response.status(Response.Status.BAD_REQUEST).entity("Parâmetro 'nome' é obrigatório").build();
			}
			List<Cliente> clientes = clienteService.buscarPorNome(nome);
			return Response.ok(clientes).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao buscar clientes: " + e.getMessage()).build();
		}
	}

	@POST
    @Transactional
//	public Response criar(Cliente cliente) {
    public RestResponse<String> cadastrar(Cliente cliente, @Context UriInfo uriInfo) {

		if (cliente == null) {
			return RestResponse.status(Response.Status.BAD_REQUEST,"cliente nulo");
		}

        try {
            if (cliente.nome == null || cliente.nome.trim().isEmpty()) {
                return RestResponse.status(Response.Status.BAD_REQUEST,"Nome é obrigatório");
            }

            if (cliente.email != null && clienteService.emailExiste(cliente.email)) {
                return RestResponse.status(Response.Status.CONFLICT,"Email já cadastrado");
            }

//            Cliente clienteCriado = clienteService.criar(cliente);
            cliente.persist();
            return RestResponse.status(Response.Status.CREATED,cliente.id.toString());
        } catch (Exception e) {
            return RestResponse.status(Response.Status.INTERNAL_SERVER_ERROR, "Erro ao criar cliente: " + e.getMessage());
        }
    }

	@PUT
	@Path("/{id}")
	public Response atualizar(@QueryParam("id") UUID id, Cliente clienteAtualizado) {
		try {
			Cliente clienteExistente = Cliente.findById(id);
			if (clienteExistente == null) {
				return Response.status(Response.Status.NOT_FOUND).entity("Cliente não encontrado").build();
			}

			// Verificar conflito de email
			if (clienteAtualizado.email != null && !clienteAtualizado.email.equals(clienteExistente.email)
					&& clienteService.emailExiste(clienteAtualizado.email)) {
				return Response.status(Response.Status.CONFLICT).entity("Email já cadastrado").build();
			}

			Cliente cliente = clienteService.atualizar(id, clienteAtualizado);
			return Response.ok(cliente).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao atualizar cliente: " + e.getMessage()).build();
		}
	}

	// DELETE /clientes/{id} - Excluir logicamente
	@DELETE
	@Path("/{id}")
	public Response excluir(@QueryParam("id") UUID id) {
		try {
			Cliente cliente = Cliente.findById(id);
			if (cliente == null) {
				return Response.status(Response.Status.NOT_FOUND).entity("Cliente não encontrado").build();
			}

			clienteService.excluir(id);
			return Response.noContent().build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao excluir cliente: " + e.getMessage()).build();
		}
	}

	// POST /clientes/{id}/pedidos - Adicionar pedido
	@POST
	@Path("/{id}/pedidos")
	public Response adicionarPedido(@QueryParam("id") UUID clienteId, Pedido pedido) {
		try {
			Cliente cliente = Cliente.findById(clienteId);
			if (cliente == null) {
				return Response.status(Response.Status.NOT_FOUND).entity("Cliente não encontrado").build();
			}

			Pedido pedidoCriado = clienteService.adicionarPedido(clienteId, pedido);
			return Response.status(Response.Status.CREATED).entity(pedidoCriado).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao adicionar pedido: " + e.getMessage()).build();
		}
	}

	// GET /clientes/{id}/pedidos - Listar pedidos do cliente
	@GET
	@Path("/{id}/pedidos")
	public Response listarPedidos(@QueryParam("id") UUID clienteId) {
		try {
			List<Pedido> pedidos = clienteService.listarPedidos(clienteId);
			return Response.ok(pedidos).build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao listar pedidos: " + e.getMessage()).build();
		}
	}

	// GET /clientes/estatisticas/contagem - Contar clientes ativos
	@GET
	@Path("/estatisticas/contagem")
	public Response contarClientesAtivos() {
		try {
			Long quantidade = clienteService.contarClientesAtivos();
			return Response.ok().entity("{\"quantidade\": " + quantidade + "}").build();
		} catch (Exception e) {
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
					.entity("Erro ao contar clientes: " + e.getMessage()).build();
		}
	}
}