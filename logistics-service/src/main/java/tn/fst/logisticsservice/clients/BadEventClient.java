package tn.fst.logisticsservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.fst.logisticsservice.dto.EventDTO;

@FeignClient(name = "event-servce")
public interface BadEventClient {

    @GetMapping("/events/{id}")
    EventDTO getEvent(@PathVariable("id") int id);
}