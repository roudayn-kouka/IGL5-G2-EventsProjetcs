
package tn.fst.logistics.controllers;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.env.Environment;
import tn.fst.logistics.entities.Logistics;
import tn.fst.logistics.services.ILogisticsService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/logistics")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LogisticsController {

    ILogisticsService logisticsService;
    Environment environment;

    // POST /logistics
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Logistics add(@RequestBody Logistics logistics) {
        log.info("POST /logistics traité par le port {}",
                environment.getProperty("local.server.port"));
        return logisticsService.addLogistics(logistics);
    }

    // PUT /logistics
    @PutMapping
    public Logistics update(@RequestBody Logistics logistics) {
        log.info("PUT /logistics traité par le port {}",
                environment.getProperty("local.server.port"));
        return logisticsService.updateLogistics(logistics);
    }

    // DELETE /logistics/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") int idLog) {
        log.info("DELETE /logistics/{} traité par le port {}",
                idLog, environment.getProperty("local.server.port"));
        logisticsService.deleteLogistics(idLog);
    }

    // GET /logistics/{id}
    @GetMapping("/{id}")
    public Logistics getById(@PathVariable("id") int idLog) {
        log.info("GET /logistics/{} traité par le port {}",
                idLog, environment.getProperty("local.server.port"));
        return logisticsService.getLogisticsById(idLog);
    }

    // GET /logistics
    @GetMapping
    public List<Logistics> getAll() {
        log.info("GET /logistics traité par le port {}",
                environment.getProperty("local.server.port"));
        return logisticsService.getAllLogistics();
    }

    // GET /logistics/reserved
    @GetMapping("/reserved")
    public List<Logistics> getReserved() {
        log.info("GET /logistics/reserved traité par le port {}",
                environment.getProperty("local.server.port"));
        return logisticsService.getReservedLogistics();
    }

    // GET /logistics/{id}/cout
    @GetMapping("/{id}/cout")
    public float getCoutTotal(@PathVariable("id") int idLog) {
        log.info("GET /logistics/{}/cout traité par le port {}",
                idLog, environment.getProperty("local.server.port"));
        return logisticsService.calculerCoutTotal(idLog);
    }
}
