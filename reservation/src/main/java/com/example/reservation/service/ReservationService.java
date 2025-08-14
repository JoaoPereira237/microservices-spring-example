package com.example.reservation.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Optional;
import java.util.List;
import com.example.reservation.model.Reservation;
import com.example.reservation.repository.ReservationRepository;

import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.http.ResponseEntity;

@Service
@EnableCaching
public class ReservationService {
    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RestTemplate restTemplate;

    private static final String HOTEL_SERVICE_URL = "http://hotel/hotels/";

    @Cacheable(value = "reservations", key = "#id")
    public Optional<Reservation> getReservationById(Long id) {
        return this.reservationRepository.findById(id);
    }

    public Reservation saveReservation(Reservation reservation) {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                HOTEL_SERVICE_URL + reservation.getHotelId(), String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalArgumentException("Hotel não encontrado para o ID: " + reservation.getHotelId());
            }
        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException("Hotel não encontrado para o ID: " + reservation.getHotelId());
        }
        return this.reservationRepository.save(reservation);
    }

    public void deleteReservation(Long id) {
        this.reservationRepository.deleteById(id);
    }

    public List<Reservation> getAllReservations() {
        return this.reservationRepository.findAll();
    }
}
