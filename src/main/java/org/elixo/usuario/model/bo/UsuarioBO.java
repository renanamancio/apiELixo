package org.elixo.usuario.model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.elixo.usuario.model.dao.DocumentoUsuarioDAO;
import org.elixo.usuario.model.dao.UsuarioDAO;
import org.elixo.usuario.model.dto.CadastroRequestDTO;
import org.elixo.usuario.model.entity.DocumentoUsuarioEntity;
import org.elixo.usuario.model.entity.UsuarioEntity;
import org.elixo.usuario.model.enums.StatusConta;
import org.elixo.usuario.model.enums.TipoDocumento;
import org.elixo.usuario.model.enums.TipoPessoa;
import org.elixo.usuario.model.exception.*;
import org.elixo.usuario.model.util.NormalizarDocumentos;
import org.elixo.usuario.model.util.ValidarDocumento;
import org.elixo.usuario.security.exception.ContaEncerradaException;
import org.elixo.usuario.security.exception.ContaSuspensaException;

import java.util.Optional;

/**
 * Classe responsável por lidar com as regras de negócios relativas ao Usuário
 */
@ApplicationScoped
public class UsuarioBO {

    @Inject
    UsuarioDAO usuarioDAO;

    @Inject
    DocumentoUsuarioDAO documentoDAO;

    @Transactional
    public UsuarioEntity cadastrarUsuario(String firebaseUid, String email, CadastroRequestDTO requestDTO) {
        String valorDocumentoNormalizado = NormalizarDocumentos.normalizar(requestDTO.valorDocumento());
        if (email == null) {
            throw new EmailObrigatorioException("E-mail é obrigatório para cadastro");
        }
        if (usuarioDAO.buscarPorFirebaseUid(firebaseUid).isPresent()) {
            throw new ContaJaExisteException("Usuário já cadastrado");
        }

        if (valorDocumentoNormalizado == null) {
            throw new DocumentoInvalidoException("Documento inválido");
        }
        boolean valido;
        TipoDocumento tipo;
        if (requestDTO.tipoPessoa() == TipoPessoa.PF) {
            valido = ValidarDocumento.isValidoCpf(valorDocumentoNormalizado);
            tipo = TipoDocumento.CPF;
        } else if (requestDTO.tipoPessoa() == TipoPessoa.PJ) {
            valido = ValidarDocumento.isValidoCnpj(valorDocumentoNormalizado);
            tipo = TipoDocumento.CNPJ;
        } else {
            throw new DocumentoInvalidoException("Tipo de pessoa inválido");
        }
        if (!valido) {
            throw new DocumentoInvalidoException("Documento inválido");
        }

        if (documentoDAO.existePorValor(valorDocumentoNormalizado)) {
            throw new DocumentoJaCadastradoException("Documento já cadastrado");
        }


        UsuarioEntity usuario = new UsuarioEntity(
                firebaseUid,
                requestDTO.nome(),
                requestDTO.tipoPessoa(),
                email
        );

        DocumentoUsuarioEntity documento = new DocumentoUsuarioEntity(
                usuario,
                tipo,
                valorDocumentoNormalizado);

        usuarioDAO.cadastrarUsuario(usuario);
        documentoDAO.cadastrarDocumento(documento);

        return usuario;
    }

    @Transactional
    public UsuarioEntity buscarUsuarioComAcesso(String firebaseUid) {
        Optional<UsuarioEntity> usuarioOp = usuarioDAO.buscarPorFirebaseUid(firebaseUid);
        if (usuarioOp.isEmpty()) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado");
        }

        UsuarioEntity usuario = usuarioOp.get();
        if (usuario.getStatusConta() == StatusConta.ENCERRADA) {
            throw new ContaEncerradaException("Conta encerrada");
        } else if (usuario.getStatusConta() == StatusConta.SUSPENSA) {
            throw new ContaSuspensaException("Conta suspensa");
        }
        return usuario;
    }
}


