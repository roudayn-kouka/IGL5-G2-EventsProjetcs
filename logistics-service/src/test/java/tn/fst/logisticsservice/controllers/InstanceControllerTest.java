package tn.fst.logisticsservice.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tn.fst.logisticsservice.clients.EventClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InstanceControllerTest {
    @Mock
    private EventClient eventClient;

    @InjectMocks
    private InstanceController controller;

    @Test
    void shouldReturnLocalInstanceInformation() {
        ReflectionTestUtils.setField(controller, "port", "8081");

        Map<String, String> result = controller.instance();

        assertEquals("logistics-service", result.get("service"));
        assertEquals("8081", result.get("port"));
    }

    @Test
    void shouldReturnEventServiceInstance() {
        Map<String, String> expected = Map.of("service", "event-service", "port", "8082");
        when(eventClient.getInstance()).thenReturn(expected);

        Map<String, String> result = controller.eventInstance();

        assertEquals(expected, result);
        verify(eventClient).getInstance();
    }
}
