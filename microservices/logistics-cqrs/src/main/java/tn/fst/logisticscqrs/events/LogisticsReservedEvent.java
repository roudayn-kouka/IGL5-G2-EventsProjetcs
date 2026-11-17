package tn.fst.logisticscqrs.events;

import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor
public class LogisticsReservedEvent {
    private String id;
}