package tn.fst.logisticsservice.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.logisticsservice.dto.EventDTO;
import tn.fst.logisticsservice.services.LogisticsService;

@RestController
@RequestMapping("/logistics")
@RequiredArgsConstructor
public class EventInfoController {

    private final LogisticsService service;

    @GetMapping("/event-info/{idEvent}")
    public EventDTO eventInfo(@PathVariable int idEvent) {
        return service.getEventInfo(idEvent);
    }
}