package tn.fst.logisticsservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import tn.fst.logisticsservice.dto.EventDTO;

import java.util.Map;

@FeignClient(name = "event-service")
public interface EventClient {

    @GetMapping("/events/{id}")
    EventDTO getEvent(@PathVariable("id") int id);

    @GetMapping("/events/instance")
    Map<String, String> getInstance();

    @GetMapping("/events/faults/slow")
    EventDTO getSlowEvent(@RequestParam("delayMs") long delayMs);

    @GetMapping("/events/faults/corrupted")
    EventDTO getCorruptedEvent();
}