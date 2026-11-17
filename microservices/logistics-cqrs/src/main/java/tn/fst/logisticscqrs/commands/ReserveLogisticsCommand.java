package tn.fst.logisticscqrs.commands;

import lombok.*;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @NoArgsConstructor @AllArgsConstructor
public class ReserveLogisticsCommand {
    @TargetAggregateIdentifier
    private String id;
}