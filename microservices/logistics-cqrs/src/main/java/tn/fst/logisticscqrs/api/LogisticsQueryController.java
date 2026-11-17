package tn.fst.logisticscqrs.api;

import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;
import tn.fst.logisticscqrs.query.*;

import java.util.List;

@RestController
@RequestMapping("/cqrs/logistics")
@RequiredArgsConstructor
public class LogisticsQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public List<LogisticsView> all() {
        return queryGateway.query(new FindAllLogisticsQuery(),
                ResponseTypes.multipleInstancesOf(LogisticsView.class)).join();
    }

    @GetMapping("/{id}")
    public LogisticsView byId(@PathVariable String id) {
        return queryGateway.query(new FindLogisticsByIdQuery(id),
                ResponseTypes.instanceOf(LogisticsView.class)).join();
    }
}