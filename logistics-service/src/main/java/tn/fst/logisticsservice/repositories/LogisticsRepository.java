package tn.fst.logisticsservice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.logisticsservice.entities.Logistics;

import java.util.List;

public interface LogisticsRepository extends JpaRepository<Logistics, Integer> {
    List<Logistics> findByReserveTrue();
    List<Logistics> findByIdEvent(int idEvent);
    List<Logistics> findByIdEventAndReserveTrue(int idEvent);
}