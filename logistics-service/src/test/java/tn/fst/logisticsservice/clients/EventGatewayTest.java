package tn.fst.logisticsservice.clients;

import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.logisticsservice.dto.EventDTO;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventGatewayTest {

    private EventClient eventClient;
    private BadEventClient badEventClient;
    private EventGateway gateway;

    @BeforeEach
    void setUp() {
        eventClient = mock(EventClient.class);
        badEventClient = mock(BadEventClient.class);
        gateway = new EventGateway(eventClient, badEventClient);
    }

    private EventDTO validEvent() {
        return new EventDTO(
                1,
                "Conference",
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 12),
                150f
        );
    }

    // ---------- Appel normal ----------

    @Test
    void shouldGetEventSuccessfully() {
        EventDTO expected = validEvent();
        when(eventClient.getEvent(1)).thenReturn(expected);

        EventDTO result = gateway.getEvent(1);

        assertSame(expected, result);
        verify(eventClient).getEvent(1);
    }

    // ---------- Fallback appel normal ----------

    @Test
    void shouldReturnFallbackWhenEventServiceFails() {
        EventDTO result = gateway.getEventFallback(
                5, new RuntimeException("Service unavailable")
        );

        assertEquals(5, result.getIdEvent());
        assertEquals(EventGateway.FALLBACK_DESCRIPTION, result.getDescription());
        assertEquals(0f, result.getCout());
        assertNull(result.getDateDebut());
        assertNull(result.getDateFin());
    }

    @Test
    void shouldReturnNotFoundWhenEventDoesNotExist() {
        FeignException.NotFound exception =
                mock(FeignException.NotFound.class);

        ResponseStatusException result = assertThrows(
                ResponseStatusException.class,
                () -> gateway.getEventFallback(99, exception)
        );

        assertEquals(HttpStatus.NOT_FOUND, result.getStatus());
        assertTrue(result.getReason().contains("99"));
    }

    // ---------- Appel lent ----------

    @Test
    void shouldGetSlowEventSuccessfully() {
        EventDTO expected = validEvent();
        when(eventClient.getSlowEvent(2000L)).thenReturn(expected);

        EventDTO result = gateway.getSlowEvent(2000L);

        assertSame(expected, result);
        verify(eventClient).getSlowEvent(2000L);
    }

    @Test
    void shouldReturnSlowFallbackWhenServiceFails() {
        EventDTO result = gateway.slowFallback(
                3000L, new RuntimeException("Timeout")
        );

        assertEquals(-1, result.getIdEvent());
        assertEquals(EventGateway.FALLBACK_DESCRIPTION, result.getDescription());
        assertEquals(0f, result.getCout());
    }

    // ---------- Réponse corrompue ----------

    @Test
    void shouldAcceptValidCorruptedEndpointResponse() {
        EventDTO expected = validEvent();
        when(eventClient.getCorruptedEvent()).thenReturn(expected);

        EventDTO result = gateway.getCorruptedEvent();

        assertSame(expected, result);
        verify(eventClient).getCorruptedEvent();
    }

    @Test
    void shouldRejectNullResponse() {
        when(eventClient.getCorruptedEvent()).thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> gateway.getCorruptedEvent()
        );
    }

    @Test
    void shouldRejectNullDescription() {
        EventDTO event = new EventDTO(
                1, null,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 12),
                100f
        );

        when(eventClient.getCorruptedEvent()).thenReturn(event);

        assertThrows(
                IllegalStateException.class,
                () -> gateway.getCorruptedEvent()
        );
    }

    @Test
    void shouldRejectBlankDescription() {
        EventDTO event = new EventDTO(
                1, "   ",
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 12),
                100f
        );

        when(eventClient.getCorruptedEvent()).thenReturn(event);

        assertThrows(
                IllegalStateException.class,
                () -> gateway.getCorruptedEvent()
        );
    }

    @Test
    void shouldRejectNegativeCost() {
        EventDTO event = new EventDTO(
                1, "Conference",
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 12),
                -10f
        );

        when(eventClient.getCorruptedEvent()).thenReturn(event);

        assertThrows(
                IllegalStateException.class,
                () -> gateway.getCorruptedEvent()
        );
    }

    @Test
    void shouldRejectInconsistentDates() {
        EventDTO event = new EventDTO(
                1, "Conference",
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 10),
                100f
        );

        when(eventClient.getCorruptedEvent()).thenReturn(event);

        assertThrows(
                IllegalStateException.class,
                () -> gateway.getCorruptedEvent()
        );
    }

    @Test
    void shouldAcceptEventWhenOneDateIsNull() {
        EventDTO event = new EventDTO(
                1, "Conference",
                LocalDate.of(2026, 12, 10),
                null,
                100f
        );

        when(eventClient.getCorruptedEvent()).thenReturn(event);

        assertSame(event, gateway.getCorruptedEvent());
    }

    // ---------- Fallback réponse corrompue ----------

    @Test
    void shouldReturnCorruptedFallback() {
        EventDTO result = gateway.corruptedFallback(
                new IllegalStateException("Invalid response")
        );

        assertEquals(-1, result.getIdEvent());
        assertEquals(EventGateway.FALLBACK_DESCRIPTION, result.getDescription());
        assertEquals(0f, result.getCout());
    }

    // ---------- URL incorrecte ----------

    @Test
    void shouldGetEventFromBadUrlClient() {
        EventDTO expected = validEvent();
        when(badEventClient.getEvent(7)).thenReturn(expected);

        EventDTO result = gateway.getEventBadUrl(7);

        assertSame(expected, result);
        verify(badEventClient).getEvent(7);
    }

    @Test
    void shouldReturnBadUrlFallback() {
        EventDTO result = gateway.badUrlFallback(
                7, new RuntimeException("Connection refused")
        );

        assertEquals(7, result.getIdEvent());
        assertEquals(EventGateway.FALLBACK_DESCRIPTION, result.getDescription());
        assertEquals(0f, result.getCout());
    }
}