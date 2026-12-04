package tn.fst.logisticsservice.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.logisticsservice.clients.EventGateway;
import tn.fst.logisticsservice.dto.EventDTO;

@RestController
@RequestMapping("/logistics/faults")
@RequiredArgsConstructor
public class FaultDemoController {

    private final EventGateway gateway;

    @GetMapping("/slow")
    public EventDTO slow(@RequestParam(defaultValue = "7000") long delayMs) {
        return gateway.getSlowEvent(delayMs);
    }

    @GetMapping("/corrupted")
    public EventDTO corrupted() {
        return gateway.getCorruptedEvent();
    }

    @GetMapping("/network")
    public EventDTO network() {
        return gateway.getEventBadUrl(1);
    }
}