package org.elixo.anuncio.model.bo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.elixo.anuncio.model.dao.AnuncioDAO;
import org.elixo.anuncio.model.dao.OperacaoAnuncioDAO;
import org.elixo.anuncio.model.dto.AnuncioResponseDTO;
import org.elixo.anuncio.model.dto.EventoAnuncioResponseDTO;
import org.elixo.anuncio.model.entity.AnuncioEntity;
import org.elixo.anuncio.model.entity.OperacaoAnuncioEntity;
import org.elixo.anuncio.model.enums.TipoOperacaoAnuncio;
import org.elixo.anuncio.model.exception.AnuncioInvalidoException;
import org.elixo.anuncio.model.exception.ConflitoAnuncioException;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

/** Guarda o resultado original de cada comando na mesma transação do anúncio. */
@ApplicationScoped
@Transactional(Transactional.TxType.MANDATORY)
public class OperacaoAnuncioBO {

    @Inject
    AnuncioDAO anuncioDAO;

    @Inject
    OperacaoAnuncioDAO operacaoAnuncioDAO;

    @Inject
    ObjectMapper objectMapper;

    @Inject
    Event<EventoAnuncioResponseDTO> eventos;

    public String identificarPedido(UUID chave, Object pedido) {
        if (chave == null || pedido == null) {
            throw new AnuncioInvalidoException("Informe Idempotency-Key e os dados da operação.");
        }
        try {
            byte[] dados = objectMapper.writeValueAsBytes(pedido);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(dados));
        } catch (JsonProcessingException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Falha ao identificar a operação", e);
        }
    }

    public Optional<AnuncioResponseDTO> buscarResposta(UUID geradorId, TipoOperacaoAnuncio tipo, UUID chave,
                                                       UUID anuncioId, String resumo) {
        var anterior = operacaoAnuncioDAO.buscarPorChave(geradorId, tipo, chave);
        if (anterior.isEmpty()) {
            return Optional.empty();
        }
        OperacaoAnuncioEntity registro = anterior.get();
        if (!registro.getResumo().equals(resumo) || (anuncioId != null && !anuncioId.equals(registro.getAnuncioId()))) {
            throw new ConflitoAnuncioException("CHAVE_REUTILIZADA", "Esta chave já foi usada com outros dados.");
        }
        try {
            return Optional.of(objectMapper.readValue(registro.getResposta(), AnuncioResponseDTO.class));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao recuperar a operação", e);
        }
    }

    public AnuncioResponseDTO registrarOperacao(AnuncioEntity anuncio, TipoOperacaoAnuncio tipo, UUID chave,
                                                  String resumo, BigDecimal acrescimo) {
        anuncioDAO.sincronizar();
        AnuncioResponseDTO resultado = AnuncioResponseDTO.converter(anuncio, null);
        try {
            String resposta = objectMapper.writeValueAsString(resultado);
            var operacao = new OperacaoAnuncioEntity(resultado.geradorId(), resultado.id(), tipo, chave,
                    resumo, resposta, acrescimo);
            operacaoAnuncioDAO.cadastrarOperacao(operacao);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao registrar a operação", e);
        }
        eventos.fire(new EventoAnuncioResponseDTO(resultado.id(), resultado.versao(), resultado.estado()));
        return resultado;
    }
}
