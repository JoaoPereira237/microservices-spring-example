package com.example.hotel.controller;

import com.example.hotel.model.Hotel;
import com.example.hotel.service.HotelService;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.*;

@WebMvcTest(controllers = HotelController.class)
class HotelControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HotelService hotelService;

    @Test
    void getAllHotels_returnsOkAndEmptyList() throws Exception {
        Mockito.when(hotelService.getAllHotels()).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/hotels"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getHotelById_returnsOkWhenFound() throws Exception {
        Hotel h = new Hotel();
        h.setId(new ObjectId());
        h.setName("H1");
        Mockito.when(hotelService.getHotelById(anyString())).thenReturn(Optional.of(h));

        mockMvc.perform(get("/hotels/" + h.getId().toHexString()))
                .andExpect(status().isOk());
    }

    @Test
    void createHotel_returnsOk() throws Exception {
        String body = "{\"name\":\"H2\",\"street\":\"S1\",\"city\":\"C1\",\"country\":\"PT\"}";
        Mockito.when(hotelService.saveHotel(any(Hotel.class))).thenAnswer(inv -> {
            Hotel saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(new ObjectId());
            return saved;
        });
        mockMvc.perform(post("/hotels").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void deleteHotel_returnsOk() throws Exception {
        mockMvc.perform(delete("/hotels/" + new ObjectId().toHexString()))
                .andExpect(status().isOk());
    }
}
