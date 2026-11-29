package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.CityRequest;
import com.example.bloodbank.entity.CityEntity;
import com.example.bloodbank.entity.ClientEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.CityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CitiesServiceTest {

    private CityRepository cityRepository;
    private CitiesService citiesService;

    @BeforeEach
    void setUp() {
        cityRepository = mock(CityRepository.class);
        citiesService = new CitiesService(cityRepository);
    }

    @Test
    void findByIdReturnsCityWhenFound() {
        CityEntity city = new CityEntity();
        when(cityRepository.findById(7L)).thenReturn(Optional.of(city));

        assertSame(city, citiesService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenCityDoesNotExist() {
        when(cityRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> citiesService.findById(7L)
        );

        assertEquals("City with id 7 not found", exception.getMessage());
    }

    @Test
    void createSavesCityWithRequestFields() {
        CityRequest request = new CityRequest();
        request.setName("Los Angeles");
        request.setStateId(3L);
        when(cityRepository.save(any(CityEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        citiesService.create(request);

        var savedCity = org.mockito.ArgumentCaptor.forClass(CityEntity.class);
        verify(cityRepository).save(savedCity.capture());
        assertEquals("Los Angeles", savedCity.getValue().getName());
        assertEquals(3L, savedCity.getValue().getStateId());
        assertNotNull(savedCity.getValue().getCreatedAt());
    }

    @Test
    void deleteDoesNotRemoveCityWhenItHasClients() {
        CityEntity city = new CityEntity();
        city.setClients(List.of(new ClientEntity()));

        assertFalse(citiesService.delete(city));

        verify(cityRepository, never()).delete(city);
    }
}
