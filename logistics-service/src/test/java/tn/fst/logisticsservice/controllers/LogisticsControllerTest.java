package tn.fst.logisticsservice.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.fst.logisticsservice.entities.Logistics;
import tn.fst.logisticsservice.services.LogisticsService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class LogisticsControllerTest {

    @Mock
    private LogisticsService service;

    @InjectMocks
    private LogisticsController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private Logistics sample() {
        Logistics logistics = new Logistics();
        logistics.setIdLog(1);
        logistics.setDescription("Sonorisation");
        logistics.setReserve(true);
        logistics.setPrixUnit(25f);
        logistics.setQuantite(4);
        logistics.setIdEvent(10);
        return logistics;
    }

    @Test
    void addShouldReturnCreatedLogistics() throws Exception {
        when(service.add(any(Logistics.class))).thenReturn(sample());

        mockMvc.perform(post("/logistics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Sonorisation\",\"reserve\":true,\"prixUnit\":25.0,\"quantite\":4,\"idEvent\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idLog").value(1))
                .andExpect(jsonPath("$.description").value("Sonorisation"));

        verify(service).add(any(Logistics.class));
    }

    @Test
    void getAllShouldReturnLogisticsList() throws Exception {
        when(service.getAll()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/logistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idLog").value(1));

        verify(service).getAll();
    }

    @Test
    void getByIdShouldReturnLogistics() throws Exception {
        when(service.getById(1)).thenReturn(sample());

        mockMvc.perform(get("/logistics/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idLog").value(1));

        verify(service).getById(1);
    }

    @Test
    void updateShouldReturnUpdatedLogistics() throws Exception {
        when(service.update(eq(1), any(Logistics.class))).thenReturn(sample());

        mockMvc.perform(put("/logistics/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Sonorisation\",\"reserve\":true,\"prixUnit\":25.0,\"quantite\":4,\"idEvent\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idLog").value(1));

        verify(service).update(eq(1), any(Logistics.class));
    }

    @Test
    void deleteShouldReturnSuccess() throws Exception {
        mockMvc.perform(delete("/logistics/1"))
                .andExpect(status().isOk());

        verify(service).delete(1);
    }

    @Test
    void getReservedShouldReturnReservedList() throws Exception {
        when(service.getReserved()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/logistics/reserved"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reserve").value(true));

        verify(service).getReserved();
    }

    @Test
    void getByEventShouldReturnEventList() throws Exception {
        when(service.getByEvent(10)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/logistics/by-event/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idEvent").value(10));

        verify(service).getByEvent(10);
    }

    @Test
    void getReservedByEventShouldReturnReservedEventList() throws Exception {
        when(service.getReservedByEvent(10)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/logistics/by-event/10/reserved"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reserve").value(true));

        verify(service).getReservedByEvent(10);
    }

    @Test
    void coutShouldReturnLogisticsCost() throws Exception {
        when(service.calculerCout(1)).thenReturn(100f);

        mockMvc.perform(get("/logistics/1/cout"))
                .andExpect(status().isOk())
                .andExpect(content().string("100.0"));

        verify(service).calculerCout(1);
    }

    @Test
    void coutEventShouldReturnEventCost() throws Exception {
        when(service.calculerCoutEvent(10)).thenReturn(130f);

        mockMvc.perform(get("/logistics/by-event/10/cout"))
                .andExpect(status().isOk())
                .andExpect(content().string("130.0"));

        verify(service).calculerCoutEvent(10);
    }
}