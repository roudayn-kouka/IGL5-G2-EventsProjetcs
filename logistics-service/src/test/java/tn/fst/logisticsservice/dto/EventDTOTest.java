package tn.fst.logisticsservice.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EventDTOTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        EventDTO dto = new EventDTO();

        dto.setIdEvent(1);
        dto.setDescription("Conference");
        dto.setDateDebut(LocalDate.of(2026, 12, 10));
        dto.setDateFin(LocalDate.of(2026, 12, 12));
        dto.setCout(150.0f);

        assertEquals(1, dto.getIdEvent());
        assertEquals("Conference", dto.getDescription());
        assertEquals(LocalDate.of(2026, 12, 10), dto.getDateDebut());
        assertEquals(LocalDate.of(2026, 12, 12), dto.getDateFin());
        assertEquals(150.0f, dto.getCout());
    }

    @Test
    void testAllArgsConstructorEqualsAndHashCode() {
        LocalDate debut = LocalDate.of(2026, 12, 10);
        LocalDate fin = LocalDate.of(2026, 12, 12);

        EventDTO dto1 = new EventDTO(1, "Conference", debut, fin, 150.0f);
        EventDTO dto2 = new EventDTO(1, "Conference", debut, fin, 150.0f);
        EventDTO dto3 = new EventDTO(2, "Workshop", debut, fin, 200.0f);

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());

        assertNotEquals(dto1, dto3);
        assertNotEquals(dto1, null);
        assertNotEquals(dto1, "autre objet");

        assertNotNull(dto1.toString());
    }
}