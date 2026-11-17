package tn.fst.logisticscqrs.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import tn.fst.logisticscqrs.commands.CreateLogisticsCommand;
import tn.fst.logisticscqrs.commands.ReserveLogisticsCommand;
import tn.fst.logisticscqrs.events.LogisticsCreatedEvent;
import tn.fst.logisticscqrs.events.LogisticsReservedEvent;

@Aggregate
public class LogisticsAggregate {

    @AggregateIdentifier
    private String id;
    private boolean reserve;

    protected LogisticsAggregate() { }

    @CommandHandler
    public LogisticsAggregate(CreateLogisticsCommand c) {
        if (c.getPrixUnit() < 0 || c.getQuantite() <= 0) {
            throw new IllegalArgumentException("Prix negatif ou quantite invalide");
        }
        AggregateLifecycle.apply(new LogisticsCreatedEvent(
                c.getId(), c.getDescription(), c.getPrixUnit(), c.getQuantite()));
    }

    @CommandHandler
    public void handle(ReserveLogisticsCommand c) {
        if (reserve) {
            throw new IllegalStateException("Logistique deja reservee");
        }
        AggregateLifecycle.apply(new LogisticsReservedEvent(id));
    }

    @EventSourcingHandler
    public void on(LogisticsCreatedEvent e) {
        this.id = e.getId();
        this.reserve = false;
    }

    @EventSourcingHandler
    public void on(LogisticsReservedEvent e) {
        this.reserve = true;
    }
}