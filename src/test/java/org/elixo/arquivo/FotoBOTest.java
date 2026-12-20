package org.elixo.arquivo;

import org.elixo.arquivo.model.bo.FotoBO;
import org.elixo.arquivo.model.exception.ArquivoInvalidoException;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class FotoBOTest {
    private final FotoBO fotoBO = new FotoBO();

    @Test
    void decodificaWebpSemConfiarNaExtensao() {
        byte[] webp = Base64.getDecoder().decode("UklGRiIAAABXRUJQVlA4IBYAAAAwAQCdASoBAAEADsD+JaQAA3AAAAAA");
        assertEquals("image/webp", fotoBO.validarFoto(webp).mimeType());
    }

    @Test
    void rejeitaArquivoVazioGrandeOuTruncado() {
        assertThrows(ArquivoInvalidoException.class, () -> fotoBO.validarFoto(new byte[0]));
        assertThrows(ArquivoInvalidoException.class, () -> fotoBO.validarFoto(new byte[10_000_001]));
        assertThrows(ArquivoInvalidoException.class, () -> fotoBO.validarFoto(new byte[]{(byte) 0xff, (byte) 0xd8, 0}));
    }
}
