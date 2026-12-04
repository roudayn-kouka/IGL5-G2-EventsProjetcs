package tn.fst.logisticsservice.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.logisticsservice.clients.EventGateway;
import tn.fst.logisticsservice.dto.EventDTO;
import tn.fst.logisticsservice.entities.Logistics;
import tn.fst.logisticsservice.repositories.LogisticsRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogisticsService {

    private final LogisticsRepository repository;
    private final EventGateway eventGateway;

    public Logistics add(Logistics logistics) {
        EventDTO event = eventGateway.getEvent(logistics.getIdEvent());
        if (EventGateway.FALLBACK_DESCRIPTION.equals(event.getDescription())) {
            log.warn("event-service indisponible : logistique créée sans vérification de l'event {}",
                    logistics.getIdEvent());
        }
        return repository.save(logistics);
    }

    public EventDTO getEventInfo(int idEvent) {
        return eventGateway.getEvent(idEvent);
    }

    public Logistics update(int idLog, Logistics logistics) {
        Logistics existing = getById(idLog);
        existing.setDescription(logistics.getDescription());
        existing.setReserve(logistics.isReserve());
        existing.setPrixUnit(logistics.getPrixUnit());
        existing.setQuantite(logistics.getQuantite());
        existing.setIdEvent(logistics.getIdEvent());
        return repository.save(existing);
    }

    public void delete(int idLog) {
        repository.delete(getById(idLog));
    }

    public Logistics getById(int idLog) {
        return repository.findById(idLog).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Logistics introuvable : " + idLog));
    }

    public List<Logistics> getAll() {
        return repository.findAll();
    }

    public List<Logistics> getReserved() {
        return repository.findByReserveTrue();
    }

    public List<Logistics> getByEvent(int idEvent) {
        return repository.findByIdEvent(idEvent);
    }

    public List<Logistics> getReservedByEvent(int idEvent) {
        return repository.findByIdEventAndReserveTrue(idEvent);
    }

    public float calculerCout(int idLog) {
        Logistics l = getById(idLog);
        return l.getPrixUnit() * l.getQuantite();
    }

    public float calculerCoutEvent(int idEvent) {
        float somme = 0f;
        for (Logistics l : repository.findByIdEventAndReserveTrue(idEvent)) {
            somme += l.getPrixUnit() * l.getQuantite();
        }
        return somme;
    }
}