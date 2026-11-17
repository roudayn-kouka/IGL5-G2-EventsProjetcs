package tn.fst.logisticscqrs.query;

import lombok.RequiredArgsConstructor;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import tn.fst.logisticscqrs.events.LogisticsCreatedEvent;
import tn.fst.logisticscqrs.events.LogisticsReservedEvent;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LogisticsProjection {

    private final LogisticsViewRepository repository;

    @EventHandler
    public void on(LogisticsCreatedEvent e) {
        repository.save(new LogisticsView(
                e.getId(), e.getDescription(), e.getPrixUnit(), e.getQuantite(), false));
    }

    @EventHandler
    public void on(LogisticsReservedEvent e) {
        repository.findById(e.getId()).ifPresent(v -> {
            v.setReserve(true);
            repository.save(v);
        });
    }

    @QueryHandler
    public List<LogisticsView> handle(FindAllLogisticsQuery q) {
        return repository.findAll();
    }

    @QueryHandler
    public LogisticsView handle(FindLogisticsByIdQuery q) {
        return repository.findById(q.getId()).orElse(null);
    }
}