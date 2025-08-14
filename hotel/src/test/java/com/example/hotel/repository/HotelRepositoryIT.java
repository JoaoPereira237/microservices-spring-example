package com.example.hotel.repository;

import com.example.hotel.model.Hotel;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@Testcontainers
@DataMongoTest
class HotelRepositoryIT {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:6.0");

    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry registry) {
        registry.add("eureka.client.enabled", () -> false);
        registry.add("spring.data.mongodb.uri", mongo::getConnectionString);
        registry.add("spring.data.mongodb.database", () -> "test");
    }

    @Autowired
    private HotelRepository repository;

    @Test
    void saveAndFind() {
        Hotel h = new Hotel();
        h.setId(new ObjectId());
        h.setName("Test Hotel");
        h.setCity("Porto");
        h.setCountry("PT");
        repository.save(h);

        List<Hotel> all = repository.findAll();
        assertThat(all).isNotEmpty();
        assertThat(all.get(0).getName()).isEqualTo("Test Hotel");

        assertThat(repository.findById(h.getId())).isPresent();
    }
}
