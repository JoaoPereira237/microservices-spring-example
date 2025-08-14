package com.example.reservation;

import com.example.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
        "spring.data.jpa.repositories.enabled=false",
        "eureka.client.enabled=false"
})
class ReservationApplicationTests {

    @MockBean
    private ReservationRepository reservationRepository;

    @Test
    void contextLoads() {
    }

}
