package org.elixo.arquivo.model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.elixo.arquivo.model.dao.AcessoUsuarioDAO;
import org.elixo.arquivo.model.exception.ContaInativaException;
import org.elixo.arquivo.model.exception.PerfilIncompletoException;
import org.elixo.usuario.model.dao.DocumentoUsuarioDAO;
import org.elixo.usuario.model.dao.UsuarioDAO;
import org.elixo.usuario.model.entity.UsuarioEntity;
import org.elixo.usuario.model.enums.StatusConta;

@ApplicationScoped
public class AcessoUsuarioBO {

    @Inject
    UsuarioDAO usuarioDAO;

    @Inject
    DocumentoUsuarioDAO documentoUsuarioDAO;

    @Inject
    AcessoUsuarioDAO acessoUsuarioDAO;

    public UsuarioEntity buscarUsuarioComAcesso(String firebaseUid) {
        UsuarioEntity usuario = usuarioDAO.buscarPorFirebaseUid(firebaseUid)
                .orElseThrow(PerfilIncompletoException::new);
        validarConta(usuario);
        return usuario;
    }

    @Transactional(Transactional.TxType.MANDATORY)
    public UsuarioEntity buscarUsuarioParaEscrita(String firebaseUid) {
        UsuarioEntity usuario = buscarUsuarioComAcesso(firebaseUid);
        acessoUsuarioDAO.bloquearUsuario(usuario);
        validarConta(usuario);
        var documento = documentoUsuarioDAO.buscarPorUsuarioId(usuario.getId())
                .orElseThrow(PerfilIncompletoException::new);
        if (documento.getTipoDocumento() != usuario.getTipoDocumentoAtivo()) {
            throw new PerfilIncompletoException();
        }
        return usuario;
    }

    private void validarConta(UsuarioEntity usuario) {
        if (usuario.getStatusConta() != StatusConta.ATIVA) {
            throw new ContaInativaException("A conta está suspensa ou encerrada.");
        }
    }
}
