package tn.fst.logisticsservice.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.logisticsservice.clients.EventClient;

import java.util.Map;

@RestController
@RequestMapping("/logistics")
@RequiredArgsConstructor
public class InstanceController {

    private final EventClient eventClient;

    @Value("${server.port}")
    private String port;

    @GetMapping("/instance")
    public Map<String, String> instance() {
        return Map.of("service", "logistics-service", "port", port);
    }

    // Montre quelle instance d'event-service Feign a choisie
    @GetMapping("/event-instance")
    public Map<String, String> eventInstance() {
        return eventClient.getInstance();
    }
}