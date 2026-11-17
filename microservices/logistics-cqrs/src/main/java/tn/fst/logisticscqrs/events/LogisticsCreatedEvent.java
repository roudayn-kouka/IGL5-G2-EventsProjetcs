package tn.fst.logisticscqrs.events;

import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor
public class LogisticsCreatedEvent {
    private String id;
    private String description;
    private float prixUnit;
    private int quantite;
}