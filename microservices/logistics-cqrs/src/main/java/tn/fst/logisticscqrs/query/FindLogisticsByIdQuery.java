package tn.fst.logisticscqrs.query;

import lombok.*;

@Getter @NoArgsConstructor @AllArgsConstructor
public class FindLogisticsByIdQuery {
    private String id;
}