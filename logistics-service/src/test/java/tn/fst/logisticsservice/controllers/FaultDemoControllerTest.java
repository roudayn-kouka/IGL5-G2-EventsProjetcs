package tn.fst.logisticsservice.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.fst.logisticsservice.clients.EventGateway;
import tn.fst.logisticsservice.dto.EventDTO;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FaultDemoControllerTest {
    @Mock
    private EventGateway gateway;

    @InjectMocks
    private FaultDemoController controller;

    @Test
    void shouldReturnSlowEvent() {
        EventDTO expected = new EventDTO(1, "Slow event", null, null, 50f);
        when(gateway.getSlowEvent(3000L)).thenReturn(expected);

        EventDTO result = controller.slow(3000L);

        assertSame(expected, result);
        verify(gateway).getSlowEvent(3000L);
    }

    @Test
    void shouldReturnCorruptedEventResponse() {
        EventDTO expected = new EventDTO(-1, "Fallback", null, null, 0f);
        when(gateway.getCorruptedEvent()).thenReturn(expected);

        EventDTO result = controller.corrupted();

        assertSame(expected, result);
        verify(gateway).getCorruptedEvent();
    }

    @Test
    void shouldReturnNetworkEventResponse() {
        EventDTO expected = new EventDTO(1, "Fallback", null, null, 0f);
        when(gateway.getEventBadUrl(1)).thenReturn(expected);

        EventDTO result = controller.network();

        assertSame(expected, result);
        verify(gateway).getEventBadUrl(1);
    }
}
