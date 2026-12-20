package org.elixo.arquivo.model.bo;

import jakarta.enterprise.context.ApplicationScoped;
import org.elixo.arquivo.model.exception.ArquivoInvalidoException;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;

@ApplicationScoped
public class FotoBO {
    public static final int MAX_BYTES = 10_000_000;
    // Limita a memória necessária para decodificar imagens muito comprimidas.
    private static final int MAX_PIXELS = 25_000_000;

    public record FotoValidada(String mimeType, byte[] previa) {}

    public FotoValidada validarFoto(byte[] bytes) {
        if (bytes.length == 0 || bytes.length > MAX_BYTES) {
            throw new ArquivoInvalidoException("A foto deve ter entre 1 e 10.000.000 bytes.");
        }
        try (var entrada = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var leitores = ImageIO.getImageReaders(entrada);
            if (!leitores.hasNext()) throw fotoInvalida();
            var leitor = leitores.next();
            try {
                String tipo = switch (leitor.getFormatName().toLowerCase(Locale.ROOT)) {
                    case "jpeg" -> "image/jpeg";
                    case "png" -> "image/png";
                    case "webp" -> "image/webp";
                    default -> throw fotoInvalida();
                };
                leitor.setInput(entrada, true, true);
                if ((long) leitor.getWidth(0) * leitor.getHeight(0) > MAX_PIXELS) {
                    throw new ArquivoInvalidoException("A foto deve ter até 25 megapixels.");
                }
                leitor.addIIOReadWarningListener((origem, aviso) -> { throw fotoInvalida(); });
                var imagem = leitor.read(0);
                try {
                    return new FotoValidada(tipo, previaSemMetadados(imagem, tipo));
                } finally {
                    imagem.flush();
                }
            } finally {
                leitor.dispose();
            }
        } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException e) {
            throw fotoInvalida();
        }
    }

    /** Só os pixels são publicados. GPS, EXIF e outros metadados ficam no original privado. */
    private static byte[] previaSemMetadados(BufferedImage foto, String tipo) throws IOException {
        double escala = Math.min(1.0, 2048.0 / Math.max(foto.getWidth(), foto.getHeight()));
        int largura = Math.max(1, (int) Math.round(foto.getWidth() * escala));
        int altura = Math.max(1, (int) Math.round(foto.getHeight() * escala));
        boolean png = "image/png".equals(tipo);
        var previa = new BufferedImage(largura, altura, png ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        var g = previa.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(foto, 0, 0, largura, altura, png ? null : Color.WHITE, null);
        } finally {
            g.dispose();
        }
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(previa, png ? "png" : "jpeg", bytes);
        return bytes.toByteArray();
    }

    private static ArquivoInvalidoException fotoInvalida() {
        return new ArquivoInvalidoException("Envie uma imagem JPEG, PNG ou WebP válida.");
    }
}
