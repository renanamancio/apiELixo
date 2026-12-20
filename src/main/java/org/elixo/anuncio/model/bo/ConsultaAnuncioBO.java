package org.elixo.anuncio.model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.elixo.anuncio.model.dao.AnuncioDAO;
import org.elixo.anuncio.model.dto.*;
import org.elixo.anuncio.model.entity.AnuncioEntity;
import org.elixo.anuncio.model.enums.OrdemAnuncio;
import org.elixo.anuncio.model.exception.AnuncioInvalidoException;
import org.elixo.anuncio.model.exception.AnuncioNaoEncontradoException;
import org.elixo.arquivo.model.bo.AcessoUsuarioBO;
import org.elixo.arquivo.model.entity.ArquivoEntity;
import org.elixo.enums.EstadoAnuncio;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ConsultaAnuncioBO {

    @Inject
    AnuncioDAO anuncioDAO;

    @Inject
    AcessoUsuarioBO acessoUsuarioBO;

    public AnuncioEntity buscarAnuncio(UUID id) {
        return anuncioDAO.buscarPorId(id)
                .filter(anuncio -> anuncio.getEstado() == EstadoAnuncio.PUBLICADO)
                .orElseThrow(() -> new AnuncioNaoEncontradoException("ANUNCIO_NAO_ENCONTRADO", "Anúncio não encontrado."));
    }

    public ArquivoEntity buscarFotoPublica(UUID id, UUID arquivoId) {
        return anuncioDAO.buscarFotoPublica(id, arquivoId)
                .orElseThrow(() -> new AnuncioNaoEncontradoException("FOTO_NAO_ENCONTRADA", "Foto não encontrada."));
    }

    @Transactional
    public PaginaAnuncioResponseDTO listarAnuncios(FiltroAnuncioRequestDTO filtro, String cursor, int limite) {
        validarCoordenadas(filtro.latitude(), filtro.longitude());
        if (filtro.latitude() == null && (filtro.raioKm() != null || filtro.ordenarPor() == OrdemAnuncio.DISTANCIA)) {
            throw new AnuncioInvalidoException("Informe latitude e longitude para buscar por distância.");
        }
        if (filtro.raioKm() != null && (!Double.isFinite(filtro.raioKm()) || filtro.raioKm() <= 0)) {
            throw new AnuncioInvalidoException("O raio de busca deve ser positivo.");
        }
        var filtros = new FiltroAnuncioRequestDTO(
                filtro.categoriaId(),
                normalizarFiltro(filtro.conservacao()),
                normalizarFiltro(filtro.cidade()),
                normalizarFiltro(filtro.bairro()),
                filtro.modalidade(),
                filtro.latitude(),
                filtro.longitude(),
                filtro.raioKm(),
                filtro.ordenarPor()
        );
        return listar(null, filtros, cursor, limite);
    }

    private String normalizarFiltro(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        if (texto.indexOf(0) >= 0) {
            throw new AnuncioInvalidoException("O filtro contém um caractere inválido.");
        }
        return texto.strip();
    }

    @Transactional
    public PaginaAnuncioResponseDTO listarMeusAnuncios(String firebaseUid, String cursor, int limite) {
        UUID geradorId = acessoUsuarioBO.buscarUsuarioComAcesso(firebaseUid).getId();
        return listar(geradorId, null, cursor, limite);
    }

    static void validarCoordenadas(Double latitude, Double longitude) {
        if (latitude == null && longitude == null) {
            return;
        }
        if (latitude == null || longitude == null || !Double.isFinite(latitude) || !Double.isFinite(longitude)
                || Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
            throw new AnuncioInvalidoException("Informe latitude e longitude válidas em conjunto.");
        }
    }

    private PaginaAnuncioResponseDTO listar(UUID geradorId, FiltroAnuncioRequestDTO filtro, String cursor, int limite) {
        if (limite < 1 || limite > 100) {
            throw new AnuncioInvalidoException("O limite deve estar entre 1 e 100.");
        }
        boolean porDistancia = filtro != null && filtro.ordenarPor() == OrdemAnuncio.DISTANCIA;
        CursorAnuncioDTO posicao = lerCursor(cursor, porDistancia);
        List<AnuncioConsultaDTO> encontrados = anuncioDAO.listar(geradorId, filtro, posicao, limite + 1);
        String proximo = encontrados.size() > limite ? criarCursor(encontrados.get(limite - 1), porDistancia) : null;
        var itens = encontrados.stream().limit(limite)
                .map(item -> AnuncioResponseDTO.converter(item.anuncio(), item.distanciaKm()))
                .toList();
        return new PaginaAnuncioResponseDTO(itens, proximo);
    }

    private String criarCursor(AnuncioConsultaDTO item, boolean porDistancia) {
        String valor = item.anuncio().getCriadoEm() + "|" + item.anuncio().getId();
        if (porDistancia) {
            valor += "|" + item.distanciaKm();
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(valor.getBytes(StandardCharsets.US_ASCII));
    }

    private CursorAnuncioDTO lerCursor(String cursor, boolean porDistancia) {
        if (cursor == null) {
            return null;
        }
        try {
            if (cursor.length() > 180) {
                throw new IllegalArgumentException();
            }
            byte[] valor = Base64.getUrlDecoder().decode(cursor);
            String[] campos = new String(valor, StandardCharsets.US_ASCII).split("[|]", -1);
            if (campos.length != (porDistancia ? 3 : 2)) {
                throw new IllegalArgumentException();
            }
            Double km = porDistancia ? Double.valueOf(campos[2]) : null;
            if (km != null && (!Double.isFinite(km) || km < 0)) {
                throw new IllegalArgumentException();
            }
            return new CursorAnuncioDTO(OffsetDateTime.parse(campos[0]), UUID.fromString(campos[1]), km);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new AnuncioInvalidoException("Cursor de anúncios inválido.");
        }
    }
}
