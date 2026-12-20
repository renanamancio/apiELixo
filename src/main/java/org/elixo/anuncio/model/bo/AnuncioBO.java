package org.elixo.anuncio.model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.elixo.anuncio.model.dao.AnuncioDAO;
import org.elixo.anuncio.model.dto.AnuncioRequestDTO;
import org.elixo.anuncio.model.dto.AnuncioResponseDTO;
import org.elixo.anuncio.model.dto.AumentarSaldoRequestDTO;
import org.elixo.anuncio.model.dto.RetirarAnuncioRequestDTO;
import org.elixo.anuncio.model.entity.AnuncioEntity;
import org.elixo.anuncio.model.entity.FotoAnuncioEntity;
import org.elixo.anuncio.model.exception.*;
import org.elixo.arquivo.model.bo.AcessoUsuarioBO;
import org.elixo.arquivo.model.bo.ArquivoBO;
import org.elixo.arquivo.model.entity.ArquivoEntity;
import org.elixo.enums.EstadoAnuncio;
import org.elixo.enums.TipoMedida;
import org.elixo.residuo.model.bo.CategoriaResiduoBO;
import org.elixo.residuo.model.entity.CategoriaResiduoEntity;
import org.elixo.usuario.model.entity.UsuarioEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static org.elixo.anuncio.model.enums.TipoOperacaoAnuncio.*;

/** Regras de publicação e alteração dos anúncios do gerador. */
@ApplicationScoped
public class AnuncioBO {

    @Inject
    AnuncioDAO anuncioDAO;

    @Inject
    CategoriaResiduoBO categoriaResiduoBO;

    @Inject
    ArquivoBO arquivoBO;

    @Inject
    AcessoUsuarioBO acessoUsuarioBO;

    @Inject
    OperacaoAnuncioBO operacaoAnuncioBO;

    @Transactional
    public AnuncioResponseDTO publicarAnuncio(String firebaseUid, UUID chave, AnuncioRequestDTO dados) {
        UsuarioEntity gerador = acessoUsuarioBO.buscarUsuarioParaEscrita(firebaseUid);
        String resumo = operacaoAnuncioBO.identificarPedido(chave, dados);
        var anterior = operacaoAnuncioBO.buscarResposta(gerador.getId(), PUBLICACAO, chave, null, resumo);
        if (anterior.isPresent()) {
            return anterior.get();
        }

        BigDecimal quantidade = validarAnuncio(dados);
        AnuncioEntity anuncio = new AnuncioEntity(gerador, EstadoAnuncio.PUBLICADO);
        preencherAnuncio(anuncio, dados, quantidade);
        anuncioDAO.cadastrarAnuncio(anuncio);
        return operacaoAnuncioBO.registrarOperacao(anuncio, PUBLICACAO, chave, resumo, null);
    }

    @Transactional
    public AnuncioResponseDTO editarAnuncio(String firebaseUid, UUID id, UUID chave, AnuncioRequestDTO dados) {
        UsuarioEntity gerador = acessoUsuarioBO.buscarUsuarioParaEscrita(firebaseUid);
        String resumo = operacaoAnuncioBO.identificarPedido(chave, dados);
        var anterior = operacaoAnuncioBO.buscarResposta(gerador.getId(), EDICAO, chave, id, resumo);
        if (anterior.isPresent()) {
            return anterior.get();
        }

        AnuncioEntity anuncio = buscarParaAlterar(id, gerador, dados.versao());
        BigDecimal quantidade = validarAnuncio(dados);
        if (dados.tipoMedida() == anuncio.getTipoMedida() && quantidade.compareTo(anuncio.getSaldoDisponivel()) > 0) {
            throw new AnuncioInvalidoException("Para aumentar a quantidade, use a operação de acréscimo de saldo.");
        }
        preencherAnuncio(anuncio, dados, quantidade);
        return operacaoAnuncioBO.registrarOperacao(anuncio, EDICAO, chave, resumo, null);
    }

    @Transactional
    public AnuncioResponseDTO aumentarSaldo(String firebaseUid, UUID id, UUID chave, AumentarSaldoRequestDTO dados) {
        UsuarioEntity gerador = acessoUsuarioBO.buscarUsuarioParaEscrita(firebaseUid);
        String resumo = operacaoAnuncioBO.identificarPedido(chave, dados);
        var anterior = operacaoAnuncioBO.buscarResposta(gerador.getId(), ACRESCIMO, chave, id, resumo);
        if (anterior.isPresent()) {
            return anterior.get();
        }

        AnuncioEntity anuncio = buscarParaAlterar(id, gerador, dados.versao());
        BigDecimal novoSaldo = validarQuantidade(dados.novoSaldoDisponivel(), anuncio.getTipoMedida());
        BigDecimal acrescimo = novoSaldo.subtract(anuncio.getSaldoDisponivel());
        if (acrescimo.signum() <= 0) {
            throw new AnuncioInvalidoException("O novo saldo deve ser maior que o atual.");
        }
        anuncio.setSaldoDisponivel(novoSaldo);
        return operacaoAnuncioBO.registrarOperacao(anuncio, ACRESCIMO, chave, resumo, acrescimo);
    }

    @Transactional
    public AnuncioResponseDTO retirarAnuncio(String firebaseUid, UUID id, UUID chave, RetirarAnuncioRequestDTO dados) {
        UsuarioEntity gerador = acessoUsuarioBO.buscarUsuarioParaEscrita(firebaseUid);
        String resumo = operacaoAnuncioBO.identificarPedido(chave, dados);
        var anterior = operacaoAnuncioBO.buscarResposta(gerador.getId(), RETIRADA, chave, id, resumo);
        if (anterior.isPresent()) {
            return anterior.get();
        }

        AnuncioEntity anuncio = buscarParaAlterar(id, gerador, dados.versao());
        anuncio.setEstado(EstadoAnuncio.RETIRADO);
        anuncio.setRetiradoEm(OffsetDateTime.now());
        return operacaoAnuncioBO.registrarOperacao(anuncio, RETIRADA, chave, resumo, null);
    }

    private AnuncioEntity buscarParaAlterar(UUID id, UsuarioEntity gerador, Integer versao) {
        if (versao == null || versao < 0) {
            throw new AnuncioInvalidoException("Informe a versão do anúncio.");
        }
        AnuncioEntity anuncio = anuncioDAO.buscarParaAtualizar(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException("ANUNCIO_NAO_ENCONTRADO", "Anúncio não encontrado."));
        if (!anuncio.getGerador().getId().equals(gerador.getId())) {
            throw new AcessoAnuncioNegadoException("Somente o proprietário pode alterar o anúncio.");
        }
        if (anuncio.getEstado() != EstadoAnuncio.PUBLICADO) {
            throw new ConflitoAnuncioException("ANUNCIO_INDISPONIVEL", "O anúncio não está mais publicado.");
        }
        if (!anuncio.getVersao().equals(versao)) {
            throw new ConflitoAnuncioException("VERSAO_DESATUALIZADA", "O anúncio mudou. Recarregue e tente novamente.");
        }
        return anuncio;
    }

    private BigDecimal validarAnuncio(AnuncioRequestDTO dados) {
        if (dados.categoriaId() == null || dados.modalidade() == null || dados.tipoMedida() == null) {
            throw new AnuncioInvalidoException("Informe a categoria, a modalidade e o tipo de medida.");
        }
        validarTexto(dados.descricao(), "descrição", 2000);
        validarTexto(dados.conservacao(), "conservação", 150);
        validarTexto(dados.cidade(), "cidade", 150);
        validarTexto(dados.bairro(), "bairro", 150);
        List<UUID> fotos = dados.fotos();
        if (fotos == null || fotos.size() < 2 || fotos.size() > 6 || fotos.stream().anyMatch(Objects::isNull)
                || new HashSet<>(fotos).size() != fotos.size()) {
            throw new AnuncioInvalidoException("Informe de 2 a 6 fotos diferentes.");
        }
        ConsultaAnuncioBO.validarCoordenadas(dados.latitude(), dados.longitude());
        return validarQuantidade(dados.quantidade(), dados.tipoMedida());
    }

    private void validarTexto(String texto, String campo, int limite) {
        if (texto == null || texto.isBlank() || texto.indexOf(0) >= 0 || texto.codePointCount(0, texto.length()) > limite) {
            throw new AnuncioInvalidoException("O campo " + campo + " deve ter de 1 a " + limite + " caracteres.");
        }
    }

    private BigDecimal validarQuantidade(String valor, TipoMedida medida) {
        if (valor == null || !valor.matches("(?:0|[1-9][0-9]{0,5})(?:[.][0-9]{1,3})?")) {
            throw new AnuncioInvalidoException("Informe até seis dígitos inteiros e três casas decimais.");
        }
        BigDecimal quantidade = new BigDecimal(valor);
        if (quantidade.signum() <= 0 || (medida == TipoMedida.UNIDADES && quantidade.stripTrailingZeros().scale() > 0)) {
            throw new AnuncioInvalidoException("A quantidade deve ser positiva e, em unidades, inteira.");
        }
        return quantidade;
    }

    private void preencherAnuncio(AnuncioEntity anuncio, AnuncioRequestDTO dados, BigDecimal quantidade) {
        // Uma categoria desativada pode ser mantida em um anúncio que já a utilizava.
        if (anuncio.getCategoria() == null || !anuncio.getCategoria().getId().equals(dados.categoriaId())) {
            CategoriaResiduoEntity categoria = categoriaResiduoBO.buscarEntity(dados.categoriaId());
            if (!categoria.isAtiva()) {
                throw new ConflitoAnuncioException("CATEGORIA_INATIVA", "Selecione uma categoria ativa.");
            }
            anuncio.setCategoria(categoria);
        }

        List<ArquivoEntity> arquivos = arquivoBO.buscarFotosDoAnuncio(anuncio.getGerador().getId(), dados.fotos());
        anuncio.setDescricao(dados.descricao().strip());
        anuncio.setConservacao(dados.conservacao().strip());
        anuncio.setCidade(dados.cidade().strip());
        anuncio.setBairro(dados.bairro().strip());
        anuncio.setModalidade(dados.modalidade());
        anuncio.setTipoMedida(dados.tipoMedida());
        anuncio.setSaldoDisponivel(quantidade);
        anuncio.setLatitude(aproximar(dados.latitude()));
        anuncio.setLongitude(aproximar(dados.longitude()));
        List<UUID> fotosAtuais = anuncio.getFotos().stream().map(foto -> foto.getArquivo().getId()).toList();
        if (!fotosAtuais.equals(dados.fotos())) {
            anuncio.getFotos().clear();
            for (int i = 0; i < arquivos.size(); i++) {
                anuncio.getFotos().add(new FotoAnuncioEntity(anuncio, arquivos.get(i), (short) (i + 1)));
            }
        }
    }

    private Double aproximar(Double coordenada) {
        return coordenada == null ? null : Math.round(coordenada * 100) / 100.0;
    }
}
