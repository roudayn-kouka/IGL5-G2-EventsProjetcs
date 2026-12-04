package tn.fst.logisticsservice.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.fst.logisticsservice.dto.LogisticsDTO;
import tn.fst.logisticsservice.entities.Logistics;
import tn.fst.logisticsservice.services.LogisticsService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/logistics")
@RequiredArgsConstructor
public class LogisticsController {

    private final LogisticsService service;

    private LogisticsDTO toDTO(Logistics logistics) {
        return new LogisticsDTO(
                logistics.getIdLog(),
                logistics.getDescription(),
                logistics.isReserve(),
                logistics.getPrixUnit(),
                logistics.getQuantite(),
                logistics.getIdEvent()
        );
    }

    private Logistics toEntity(LogisticsDTO dto) {
        return new Logistics(
                dto.getIdLog(),
                dto.getDescription(),
                dto.isReserve(),
                dto.getPrixUnit(),
                dto.getQuantite(),
                dto.getIdEvent()
        );
    }

    @PostMapping
    public LogisticsDTO add(@RequestBody LogisticsDTO dto) {
        return toDTO(service.add(toEntity(dto)));
    }

    @GetMapping
    public List<LogisticsDTO> getAll() {
        return service.getAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public LogisticsDTO getById(@PathVariable int id) {
        return toDTO(service.getById(id));
    }

    @PutMapping("/{id}")
    public LogisticsDTO update(
            @PathVariable int id,
            @RequestBody LogisticsDTO dto) {
        return toDTO(service.update(id, toEntity(dto)));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) {
        service.delete(id);
    }

    @GetMapping("/reserved")
    public List<LogisticsDTO> getReserved() {
        return service.getReserved().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/by-event/{idEvent}")
    public List<LogisticsDTO> getByEvent(@PathVariable int idEvent) {
        return service.getByEvent(idEvent).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/by-event/{idEvent}/reserved")
    public List<LogisticsDTO> getReservedByEvent(@PathVariable int idEvent) {
        return service.getReservedByEvent(idEvent).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}/cout")
    public float cout(@PathVariable int id) {
        return service.calculerCout(id);
    }

    @GetMapping("/by-event/{idEvent}/cout")
    public float coutEvent(@PathVariable int idEvent) {
        return service.calculerCoutEvent(idEvent);
    }
}