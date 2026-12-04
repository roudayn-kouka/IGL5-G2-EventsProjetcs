package tn.fst.logisticsservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogisticsDTO {

    private int idLog;
    private String description;
    private boolean reserve;
    private float prixUnit;
    private int quantite;
    private int idEvent;
}