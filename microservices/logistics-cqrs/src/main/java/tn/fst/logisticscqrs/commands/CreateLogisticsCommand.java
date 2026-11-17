package tn.fst.logisticscqrs.commands;

import lombok.*;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @NoArgsConstructor @AllArgsConstructor
public class CreateLogisticsCommand {
    @TargetAggregateIdentifier
    private String id;
    private String description;
    private float prixUnit;
    private int quantite;
}