package com.fabricio.controller;

import com.fabricio.entidade.Teste;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/teste")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TesteController {



	@POST
	@Transactional
	public Response criar(Teste teste) {
		System.out.println("==================");
//    	System.out.println(uriInfo);
		if (teste == null) {
			return Response.status(Response.Status.BAD_REQUEST).entity("Teste nulo").build();
		}

		if (teste == null || teste.nome == null || teste.nome.trim().isEmpty()) {
			return Response.status(Response.Status.BAD_REQUEST).entity("Nome é obrigatório").build();
		}

		System.out.println("controler: "+teste.teste);
		return Response.status(Response.Status.CREATED).entity("ok: " +teste.teste).build();

//        		created(uriInfo.getAbsolutePathBuilder().build());
	}
//    )


}