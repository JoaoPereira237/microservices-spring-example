package com.example.reservation.controller;

import com.example.reservation.model.Reservation;
import com.example.reservation.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ReservationController.class)
class ReservationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService service;

    @Test
    void getAll_returnsOk() throws Exception {
        Mockito.when(service.getAllReservations()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/reservations"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getById_returnsOk() throws Exception {
        Reservation r = new Reservation();
        r.setId(1L);
        r.setHotelId(1L);
        r.setGuestName("Ana");
        r.setCheckInDate(LocalDate.now());
        Mockito.when(service.getReservationById(1L)).thenReturn(Optional.of(r));
        mockMvc.perform(get("/reservations/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void create_returnsCreated() throws Exception {
        String body = "{\"hotelId\":1,\"guestName\":\"Ana\"}";
        Mockito.when(service.saveReservation(any(Reservation.class))).thenAnswer(inv -> {
            Reservation saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        mockMvc.perform(post("/reservations").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Content-Type"));
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/reservations/1"))
                .andExpect(status().isNoContent());
    }
}
