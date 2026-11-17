package tn.fst.logisticscqrs.api;

import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;
import tn.fst.logisticscqrs.commands.CreateLogisticsCommand;
import tn.fst.logisticscqrs.commands.ReserveLogisticsCommand;

import java.util.UUID;

@RestController
@RequestMapping("/cqrs/logistics")
@RequiredArgsConstructor
public class LogisticsCommandController {

    private final CommandGateway commandGateway;

    @PostMapping
    public String create(@RequestBody CreateLogisticsRequest r) {
        String id = UUID.randomUUID().toString();
        return commandGateway.sendAndWait(
                new CreateLogisticsCommand(id, r.getDescription(), r.getPrixUnit(), r.getQuantite()));
    }

    @PostMapping("/{id}/reserve")
    public String reserve(@PathVariable String id) {
        commandGateway.sendAndWait(new ReserveLogisticsCommand(id));
        return "Reservation envoyee pour " + id;
    }
}