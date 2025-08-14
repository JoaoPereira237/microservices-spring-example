package com.example.hotel.repository;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.hotel.model.Hotel;

public interface HotelRepository extends MongoRepository<Hotel, ObjectId> {
}
