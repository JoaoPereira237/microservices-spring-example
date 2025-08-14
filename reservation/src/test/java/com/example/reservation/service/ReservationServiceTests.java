package com.example.reservation.service;

import com.example.reservation.model.Reservation;
import com.example.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTests {

    @Mock
    private ReservationRepository repository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ReservationService service;

    private Reservation sample;

    @BeforeEach
    void setup() {
        sample = new Reservation();
        sample.setHotelId(1L);
        sample.setGuestName("Ana");
    }

    @Test
    void getReservationById_returnsOptional() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample));
        assertThat(service.getReservationById(1L)).contains(sample);
    }

    @Test
    void saveReservation_checksHotelViaRestTemplate_andSaves() {
        when(restTemplate.getForEntity(any(String.class), eq(String.class)))
                .thenReturn(new ResponseEntity<>("{}", HttpStatus.OK));
        when(repository.save(any(Reservation.class))).thenReturn(sample);
        Reservation saved = service.saveReservation(sample);
        assertThat(saved).isEqualTo(sample);
        verify(repository).save(any(Reservation.class));
    }

    @Test
    void saveReservation_throwsWhenHotelNotFound() {
        when(restTemplate.getForEntity(any(String.class), eq(String.class)))
                .thenThrow(HttpClientErrorException.NotFound.class);
        assertThatThrownBy(() -> service.saveReservation(sample))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Hotel não encontrado");
    }

    @Test
    void deleteReservation_delegatesToRepository() {
        service.deleteReservation(10L);
        verify(repository).deleteById(10L);
    }
}
