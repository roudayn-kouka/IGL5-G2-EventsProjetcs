package tn.fst.logisticscqrs.api;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CreateLogisticsRequest {
    private String description;
    private float prixUnit;
    private int quantite;
}