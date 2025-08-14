package com.example.hotel.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.hotel.model.Hotel;
import com.example.hotel.repository.HotelRepository;

@Service
@EnableCaching
public class HotelService {
    @Autowired
    private HotelRepository hotelRepository;

    @Cacheable(value = "hotels", key = "#id", unless = "#result == null")
    public Hotel getHotelByIdCached(String id) {
        return this.hotelRepository.findById(new ObjectId(id)).orElse(null);
    }

    public Optional<Hotel> getHotelById(String id) {
        return Optional.ofNullable(getHotelByIdCached(id));
    }

    public List<Hotel> getAllHotels() {
        return this.hotelRepository.findAll();
    }

    public Hotel saveHotel(Hotel hotel) {
        return this.hotelRepository.save(hotel);
    }

    public void deleteHotel(String id) {
        this.hotelRepository.deleteById(new ObjectId(id));
    }
}
