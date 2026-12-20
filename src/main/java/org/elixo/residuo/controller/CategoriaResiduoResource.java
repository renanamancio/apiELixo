package org.elixo.residuo.controller;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;
import org.elixo.residuo.model.bo.CategoriaResiduoBO;
import org.elixo.residuo.model.dto.AtualizarCategoriaRequest;
import org.elixo.residuo.model.dto.CategoriaResiduoDto;
import org.elixo.residuo.model.dto.CriarCategoriaRequest;
import org.elixo.residuo.model.dto.PaginaCategorias;

import java.net.URI;
import java.util.UUID;

/**
 * Rotas HTTP das categorias de resíduo.
 * Só recebe a requisição, valida os parâmetros e repassa ao BO.
 *
 * TODO: proteger POST e PATCH para administradores quando o filtro
 * de autenticação Firebase (módulo de usuário) estiver pronto.
 */
@Path("/api/v1/categorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoriaResiduoResource {

    @Inject
    CategoriaResiduoBO categoriaBO;

    @GET
    public PaginaCategorias listar(
            @QueryParam("ativas") @DefaultValue("true") boolean ativas,
            @QueryParam("cursor") String cursor,
            @QueryParam("limit") @DefaultValue("20") @Min(1) @Max(100) int limit) {
        return categoriaBO.listar(ativas, cursor, limit);
    }

    @GET
    @Path("/{id}")
    public CategoriaResiduoDto buscar(@PathParam("id") UUID id) {
        return categoriaBO.buscar(id);
    }

    @POST
    public Response criar(@Valid CriarCategoriaRequest pedido, @Context UriInfo uriInfo) {
        CategoriaResiduoDto criada = categoriaBO.criar(pedido.nome());
        URI local = uriInfo.getAbsolutePathBuilder().path(criada.id().toString()).build();
        return Response.created(local).entity(criada).build();
    }

    @PATCH
    @Path("/{id}")
    public CategoriaResiduoDto atualizar(@PathParam("id") UUID id, @Valid AtualizarCategoriaRequest pedido) {
        return categoriaBO.atualizar(id, pedido);
    }
}
