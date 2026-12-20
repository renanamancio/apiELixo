package org.elixo.anuncio.model.bo;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import org.elixo.anuncio.model.dto.EventoAnuncioResponseDTO;

@ApplicationScoped
public class EventosAnuncioBO {

    private final BroadcastProcessor<EventoAnuncioResponseDTO> eventos = BroadcastProcessor.create();

    synchronized void publicar(@Observes(during = TransactionPhase.AFTER_SUCCESS) EventoAnuncioResponseDTO alteracao) {
        eventos.onNext(alteracao);
    }

    public Multi<EventoAnuncioResponseDTO> acompanhar() {
        return eventos;
    }
}
