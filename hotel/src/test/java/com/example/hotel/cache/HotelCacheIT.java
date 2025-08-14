package com.example.hotel.cache;

import com.example.hotel.model.Hotel;
import com.example.hotel.repository.HotelRepository;
import com.example.hotel.service.HotelService;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class HotelCacheIT {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7" ).withExposedPorts(6379);

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:6.0");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        // Disable Eureka during integration tests
        r.add("eureka.client.enabled", () -> false);
        // Provide full MongoDB configuration for Testcontainers
        r.add("spring.data.mongodb.uri", mongo::getConnectionString);
        r.add("spring.data.mongodb.database", () -> "test");
        r.add("spring.redis.host", () -> redis.getHost());
        r.add("spring.redis.port", () -> redis.getFirstMappedPort());
    }

    @Autowired
    private HotelService hotelService;

    @Autowired
    private HotelRepository repository;

    @Test
    void cacheWorks() {
        Hotel h = new Hotel();
        h.setId(new ObjectId());
        h.setName("Cache Test");
        repository.save(h);

        // first call hits DB
        assertThat(hotelService.getHotelById(h.getId().toHexString())).isPresent();

        // delete from DB to ensure cache serves the value
        repository.deleteById(h.getId());

        assertThat(hotelService.getHotelById(h.getId().toHexString())).isPresent();
    }
}
