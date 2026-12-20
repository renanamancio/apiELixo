package org.elixo.arquivo.model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.elixo.arquivo.model.dao.ArquivoDAO;
import org.elixo.arquivo.model.entity.ArquivoEntity;
import org.elixo.arquivo.model.exception.*;
import org.elixo.usuario.model.entity.UsuarioEntity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ArquivoBO {

    @Inject
    ArquivoDAO arquivoDAO;

    @Inject
    AcessoUsuarioBO acessoUsuarioBO;

    @Inject
    FotoBO fotoBO;

    public ArquivoEntity enviarArquivo(String firebaseUid, UUID chave, String finalidade, Path arquivo) {
        acessoUsuarioBO.buscarUsuarioComAcesso(firebaseUid);
        if (chave == null || !"FOTO_ANUNCIO".equals(finalidade) || arquivo == null) {
            throw new ArquivoInvalidoException("Informe Idempotency-Key, finalidade FOTO_ANUNCIO e arquivo.");
        }

        byte[] bytes;
        try (var entrada = Files.newInputStream(arquivo)) {
            bytes = entrada.readNBytes(FotoBO.MAX_BYTES + 1);
        } catch (IOException e) {
            throw new ServicoIndisponivelException("FALHA_LEITURA", "Não foi possível ler a foto. Tente novamente.");
        }
        return cadastrarArquivo(firebaseUid, chave, bytes, fotoBO.validarFoto(bytes));
    }

    // Decodificar a imagem antes da transação reduz o tempo de bloqueio do usuário.
    @Transactional
    ArquivoEntity cadastrarArquivo(String firebaseUid, UUID chave, byte[] bytes, FotoBO.FotoValidada foto) {
        UsuarioEntity dono = acessoUsuarioBO.buscarUsuarioParaEscrita(firebaseUid);
        var anterior = arquivoDAO.buscarPorChave(dono.getId(), chave);
        if (anterior.isPresent()) {
            if (!Arrays.equals(bytes, anterior.get().getConteudo())) {
                throw new ChaveArquivoReutilizadaException("Esta chave já foi usada com outros dados.");
            }
            return anterior.get();
        }

        ArquivoEntity arquivo = new ArquivoEntity(dono, chave, foto.mimeType(), bytes, foto.previa());
        arquivoDAO.cadastrarArquivo(arquivo);
        return arquivo;
    }

    public ArquivoEntity buscarArquivoDoProprietario(String firebaseUid, UUID id) {
        UsuarioEntity dono = acessoUsuarioBO.buscarUsuarioComAcesso(firebaseUid);
        return arquivoDAO.buscarFotosProprias(dono.getId(), List.of(id)).stream().findFirst()
                .orElseThrow(ArquivoBO::naoEncontrado);
    }

    @Transactional
    public ArquivoEntity gerarAcesso(String firebaseUid, UUID id) {
        UsuarioEntity dono = acessoUsuarioBO.buscarUsuarioComAcesso(firebaseUid);
        ArquivoEntity arquivo = arquivoDAO.buscarParaGerarAcesso(id, dono.getId())
                .orElseThrow(ArquivoBO::naoEncontrado);
        OffsetDateTime agora = OffsetDateTime.now();
        if (arquivo.getExpiraEm() == null || !arquivo.getExpiraEm().isAfter(agora)) {
            arquivo.setChaveAcesso(UUID.randomUUID());
            arquivo.setExpiraEm(agora.plusMinutes(5));
        }
        return arquivo;
    }

    public ArquivoEntity buscarPorAcessoTemporario(UUID id, UUID chave) {
        return arquivoDAO.buscarPorAcessoTemporario(id, chave).orElseThrow(ArquivoBO::naoEncontrado);
    }

    public List<ArquivoEntity> buscarFotosDoAnuncio(UUID dono, List<UUID> ids) {
        List<ArquivoEntity> fotos = arquivoDAO.buscarFotosProprias(dono, ids);
        if (fotos.size() != ids.size()) {
            throw new ArquivoInvalidoException("Use somente fotos válidas enviadas por você.");
        }
        return fotos.stream().sorted(Comparator.comparingInt(foto -> ids.indexOf(foto.getId()))).toList();
    }

    private static ArquivoNaoEncontradoException naoEncontrado() {
        return new ArquivoNaoEncontradoException("ARQUIVO_NAO_ENCONTRADO", "Foto não encontrada.");
    }
}
