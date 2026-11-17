package tn.fst.logisticscqrs.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LogisticsView {
    @Id
    private String id;
    private String description;
    private float prixUnit;
    private int quantite;
    private boolean reserve;
}