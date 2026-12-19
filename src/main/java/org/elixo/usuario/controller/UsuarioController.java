package org.elixo.usuario.controller;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import org.elixo.security.UsuarioAutenticado;
import org.elixo.usuario.model.bo.UsuarioBO;
import org.elixo.usuario.model.dto.CadastroRequestDTO;
import org.elixo.usuario.model.dto.UsuarioResponseDTO;
import org.elixo.usuario.model.entity.UsuarioEntity;
import org.jboss.resteasy.reactive.ResponseStatus;

@Path("/usuarios")
@Authenticated
public class UsuarioController {

    @Inject
    UsuarioBO usuarioBO;

    @Inject
    UsuarioAutenticado usuarioAutenticado;

    @POST
    @ResponseStatus(201)
    public UsuarioResponseDTO cadastrarUsuario(@Valid CadastroRequestDTO requestDTO) {
        String uid = usuarioAutenticado.getUid();
        String email = usuarioAutenticado.getEmail();
        UsuarioEntity usuario = usuarioBO.cadastrarUsuario(uid, email, requestDTO);

        return UsuarioResponseDTO.converter(usuario);

    }

    @GET
    @Path("/me")
    public UsuarioResponseDTO buscarUsuarioLogado(){
        UsuarioEntity usuario = usuarioAutenticado.getUsuario();
        return UsuarioResponseDTO.converter(usuario);
    }

}
