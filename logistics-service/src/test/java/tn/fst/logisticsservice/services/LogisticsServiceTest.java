package tn.fst.logisticsservice.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.logisticsservice.clients.EventGateway;
import tn.fst.logisticsservice.dto.EventDTO;
import tn.fst.logisticsservice.entities.Logistics;
import tn.fst.logisticsservice.repositories.LogisticsRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogisticsServiceTest {

    @Mock
    private LogisticsRepository repository;

    @Mock
    private EventGateway eventGateway;

    @InjectMocks
    private LogisticsService service;

    private Logistics createLogistics(int id, float prix, int quantite, int idEvent, boolean reserve) {
        Logistics logistics = new Logistics();
        logistics.setIdLog(id);
        logistics.setDescription("Sonorisation");
        logistics.setPrixUnit(prix);
        logistics.setQuantite(quantite);
        logistics.setIdEvent(idEvent);
        logistics.setReserve(reserve);
        return logistics;
    }

    @Test
    void addShouldSaveLogisticsWhenEventIsAvailable() {
        Logistics logistics = createLogistics(1, 100f, 2, 10, true);
        EventDTO event = new EventDTO(10, "Concert", null, null, 0f);

        when(eventGateway.getEvent(10)).thenReturn(event);
        when(repository.save(logistics)).thenReturn(logistics);

        Logistics result = service.add(logistics);

        assertSame(logistics, result);
        verify(eventGateway).getEvent(10);
        verify(repository).save(logistics);
    }

    @Test
    void addShouldSaveLogisticsWhenFallbackIsReturned() {
        Logistics logistics = createLogistics(1, 100f, 2, 10, false);
        EventDTO fallback = new EventDTO(
                10, EventGateway.FALLBACK_DESCRIPTION, null, null, 0f);

        when(eventGateway.getEvent(10)).thenReturn(fallback);
        when(repository.save(logistics)).thenReturn(logistics);

        Logistics result = service.add(logistics);

        assertSame(logistics, result);
        verify(repository).save(logistics);
    }

    @Test
    void getEventInfoShouldCallGateway() {
        EventDTO event = new EventDTO(10, "Concert", null, null, 50f);
        when(eventGateway.getEvent(10)).thenReturn(event);

        EventDTO result = service.getEventInfo(10);

        assertSame(event, result);
        verify(eventGateway).getEvent(10);
    }

    @Test
    void updateShouldModifyExistingLogistics() {
        Logistics existing = createLogistics(1, 100f, 2, 10, false);
        Logistics changes = createLogistics(99, 150f, 4, 20, true);

        when(repository.findById(1)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Logistics result = service.update(1, changes);

        assertSame(existing, result);
        assertEquals("Sonorisation", result.getDescription());
        assertTrue(result.isReserve());
        assertEquals(150f, result.getPrixUnit());
        assertEquals(4, result.getQuantite());
        assertEquals(20, result.getIdEvent());
        verify(repository).save(existing);
    }

    @Test
    void deleteShouldDeleteExistingLogistics() {
        Logistics logistics = createLogistics(1, 100f, 2, 10, true);
        when(repository.findById(1)).thenReturn(Optional.of(logistics));

        service.delete(1);

        verify(repository).delete(logistics);
    }

    @Test
    void getByIdShouldReturnLogisticsWhenFound() {
        Logistics logistics = createLogistics(1, 100f, 2, 10, true);
        when(repository.findById(1)).thenReturn(Optional.of(logistics));

        Logistics result = service.getById(1);

        assertSame(logistics, result);
    }

    @Test
    void getByIdShouldThrowNotFoundWhenMissing() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getById(99)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void getAllShouldReturnRepositoryResults() {
        List<Logistics> expected = List.of(
                createLogistics(1, 100f, 2, 10, true),
                createLogistics(2, 50f, 3, 20, false)
        );
        when(repository.findAll()).thenReturn(expected);

        assertEquals(expected, service.getAll());
    }

    @Test
    void getReservedShouldReturnReservedLogistics() {
        List<Logistics> expected = List.of(
                createLogistics(1, 100f, 2, 10, true)
        );
        when(repository.findByReserveTrue()).thenReturn(expected);

        assertEquals(expected, service.getReserved());
    }

    @Test
    void getByEventShouldReturnEventLogistics() {
        List<Logistics> expected = List.of(
                createLogistics(1, 100f, 2, 10, true)
        );
        when(repository.findByIdEvent(10)).thenReturn(expected);

        assertEquals(expected, service.getByEvent(10));
    }

    @Test
    void getReservedByEventShouldReturnReservedEventLogistics() {
        List<Logistics> expected = List.of(
                createLogistics(1, 100f, 2, 10, true)
        );
        when(repository.findByIdEventAndReserveTrue(10)).thenReturn(expected);

        assertEquals(expected, service.getReservedByEvent(10));
    }

    @Test
    void calculerCoutShouldMultiplyUnitPriceByQuantity() {
        Logistics logistics = createLogistics(1, 25f, 4, 10, true);
        when(repository.findById(1)).thenReturn(Optional.of(logistics));

        assertEquals(100f, service.calculerCout(1));
    }

    @Test
    void calculerCoutEventShouldSumReservedLogistics() {
        List<Logistics> logistics = List.of(
                createLogistics(1, 25f, 4, 10, true),
                createLogistics(2, 10f, 3, 10, true)
        );
        when(repository.findByIdEventAndReserveTrue(10)).thenReturn(logistics);

        assertEquals(130f, service.calculerCoutEvent(10));
    }

    @Test
    void calculerCoutEventShouldReturnZeroWhenNoLogisticsAreReserved() {
        when(repository.findByIdEventAndReserveTrue(10)).thenReturn(List.of());

        assertEquals(0f, service.calculerCoutEvent(10));
    }
}