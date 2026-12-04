package tn.fst.logisticsservice.clients;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.logisticsservice.dto.EventDTO;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventGateway {

    public static final String FALLBACK_DESCRIPTION = "Event indisponible (fallback)";

    private final EventClient eventClient;
    private final BadEventClient badEventClient;

    // ---------- appel normal ----------
    @Retry(name = "eventService", fallbackMethod = "getEventFallback")
    @RateLimiter(name = "eventService")
    @CircuitBreaker(name = "eventService")
    public EventDTO getEvent(int idEvent) {
        log.info("Appel de event-service pour l'event {}", idEvent);
        return eventClient.getEvent(idEvent);
    }

    public EventDTO getEventFallback(int idEvent, Throwable t) {
        if (t instanceof feign.FeignException.NotFound) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event introuvable : " + idEvent);
        }
        log.warn("FALLBACK pour l'event {} : {} - {}", idEvent, t.getClass().getSimpleName(), t.getMessage());
        return new EventDTO(idEvent, FALLBACK_DESCRIPTION, null, null, 0f);
    }

    // ---------- defaillance de temps de reponse ----------
    @Retry(name = "eventService", fallbackMethod = "slowFallback")
    @RateLimiter(name = "eventService")
    @CircuitBreaker(name = "eventService")
    public EventDTO getSlowEvent(long delayMs) {
        log.info("Appel LENT de event-service (delai demande : {} ms)", delayMs);
        return eventClient.getSlowEvent(delayMs);
    }

    public EventDTO slowFallback(long delayMs, Throwable t) {
        log.warn("FALLBACK (latence, delai demande : {} ms) : {} - {}",
                delayMs, t.getClass().getSimpleName(), t.getMessage());
        return new EventDTO(-1, FALLBACK_DESCRIPTION, null, null, 0f);
    }

    // ---------- reponse incorrecte ----------
    @Retry(name = "eventService", fallbackMethod = "corruptedFallback")
    @RateLimiter(name = "eventService")
    @CircuitBreaker(name = "eventService")
    public EventDTO getCorruptedEvent() {
        log.info("Appel de event-service (reponse corrompue attendue)");
        EventDTO e = eventClient.getCorruptedEvent();
        boolean invalide = e == null
                || e.getDescription() == null || e.getDescription().isBlank()
                || e.getCout() < 0
                || (e.getDateDebut() != null && e.getDateFin() != null && e.getDateFin().isBefore(e.getDateDebut()));
        if (invalide) {
            throw new IllegalStateException("Reponse incorrecte recue de event-service : " + e);
        }
        return e;
    }

    public EventDTO corruptedFallback(Throwable t) {
        log.warn("FALLBACK (reponse incorrecte) : {}", t.getMessage());
        return new EventDTO(-1, FALLBACK_DESCRIPTION, null, null, 0f);
    }

    // ---------- erreur reseau : URL / nom de service mal configure ----------
    @Retry(name = "eventService", fallbackMethod = "badUrlFallback")
    @RateLimiter(name = "eventService")
    @CircuitBreaker(name = "eventService")
    public EventDTO getEventBadUrl(int idEvent) {
        log.info("Appel d'un service mal configure (event-servce)");
        return badEventClient.getEvent(idEvent);
    }

    public EventDTO badUrlFallback(int idEvent, Throwable t) {
        log.warn("FALLBACK (erreur reseau) : {} - {}", t.getClass().getSimpleName(), t.getMessage());
        return new EventDTO(idEvent, FALLBACK_DESCRIPTION, null, null, 0f);
    }
}