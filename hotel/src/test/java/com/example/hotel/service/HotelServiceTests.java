package com.example.hotel.service;

import com.example.hotel.model.Hotel;
import com.example.hotel.repository.HotelRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTests {

    @Mock
    private HotelRepository hotelRepository;

    @InjectMocks
    private HotelService hotelService;

    @Test
    void getHotelById_callsRepositoryWithCorrectObjectId_andReturnsOptional() {
        String id = new ObjectId().toHexString();
        Hotel hotel = new Hotel();
        hotel.setId(new ObjectId(id));
        hotel.setName("H1");
        when(hotelRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(hotel));

        Optional<Hotel> result = hotelService.getHotelById(id);

        ArgumentCaptor<ObjectId> captor = ArgumentCaptor.forClass(ObjectId.class);
        verify(hotelRepository, times(1)).findById(captor.capture());
        assertThat(captor.getValue()).isEqualTo(new ObjectId(id));
        assertThat(result).contains(hotel);
    }

    @Test
    void saveHotel_persistsAndReturnsEntity() {
        Hotel h = new Hotel();
        h.setName("H2");
        when(hotelRepository.save(any(Hotel.class))).thenAnswer(inv -> {
            Hotel saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(new ObjectId());
            return saved;
        });

        Hotel saved = hotelService.saveHotel(h);
        assertThat(saved.getId()).isNotNull();
        verify(hotelRepository, times(1)).save(any(Hotel.class));
    }

    @Test
    void deleteHotel_callsRepositoryWithCorrectObjectId() {
        String id = new ObjectId().toHexString();
        hotelService.deleteHotel(id);
        ArgumentCaptor<ObjectId> captor = ArgumentCaptor.forClass(ObjectId.class);
        verify(hotelRepository, times(1)).deleteById(captor.capture());
        assertThat(captor.getValue()).isEqualTo(new ObjectId(id));
    }
}
