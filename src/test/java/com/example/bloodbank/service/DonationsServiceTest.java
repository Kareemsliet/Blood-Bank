package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.DonationRequest;
import com.example.bloodbank.entity.DonationEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.DonationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DonationsServiceTest {

    private DonationRepository donationRepository;
    private DonationsService donationsService;

    @BeforeEach
    void setUp() {
        donationRepository = mock(DonationRepository.class);
        donationsService = new DonationsService(donationRepository);
    }

    @Test
    void findByIdReturnsDonationWhenFound() {
        DonationEntity donation = new DonationEntity();
        when(donationRepository.findById(7L)).thenReturn(Optional.of(donation));

        assertSame(donation, donationsService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenDonationDoesNotExist() {
        when(donationRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> donationsService.findById(7L)
        );

        assertEquals("Donation with id 7 not found", exception.getMessage());
    }

    @Test
    void createSavesDonationWithRequestFieldsAndCreationTime() {
        DonationRequest request = new DonationRequest();
        request.setClientId(2L);
        request.setName("Ava");
        request.setAge(25);
        request.setPhone("555-0100");
        request.setCityId(3L);
        request.setBloodType("A+");
        request.setAddress("Main Street");
        request.setAmount(1);
        when(donationRepository.save(any(DonationEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        donationsService.create(request);

        var savedDonation = org.mockito.ArgumentCaptor.forClass(DonationEntity.class);
        verify(donationRepository).save(savedDonation.capture());
        assertEquals("Ava", savedDonation.getValue().getName());
        assertEquals(2L, savedDonation.getValue().getClientId());
        assertEquals(3L, savedDonation.getValue().getCityId());
        assertNotNull(savedDonation.getValue().getCreatedAt());
    }
}
