package org.elixo.arquivo.model.dto;

import java.net.URI;
import java.time.OffsetDateTime;

public record ArquivoLinkResponseDTO(URI url, OffsetDateTime expiraEm) {
}
