package tn.fst.logisticsservice.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.fst.logisticsservice.dto.EventDTO;
import tn.fst.logisticsservice.services.LogisticsService;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventInfoControllerTest {
    @Mock
    private LogisticsService service;

    @InjectMocks
    private EventInfoController controller;

    @Test
    void shouldReturnEventInfo() {
        EventDTO expected = new EventDTO(1, "Conference", null, null, 100f);
        when(service.getEventInfo(1)).thenReturn(expected);

        EventDTO result = controller.eventInfo(1);

        assertSame(expected, result);
        verify(service).getEventInfo(1);
    }
}
