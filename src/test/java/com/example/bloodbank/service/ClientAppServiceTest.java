package com.example.bloodbank.service;

import com.example.bloodbank.entity.DonationEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.BlogRepository;
import com.example.bloodbank.repository.ClientRepository;
import com.example.bloodbank.repository.DonationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientAppServiceTest {

    private DonationRepository donationRepository;
    private ClientAppService clientAppService;

    @BeforeEach
    void setUp() {
        ClientRepository clientRepository = mock(ClientRepository.class);
        donationRepository = mock(DonationRepository.class);
        BlogRepository blogRepository = mock(BlogRepository.class);
        clientAppService = new ClientAppService(
                clientRepository,
                donationRepository,
                blogRepository
        );
    }

    @Test
    void findDonationReturnsDonationForOwningClient() {
        DonationEntity donation = new DonationEntity();
        when(donationRepository.findByIdAndClientId(7L, 3L))
                .thenReturn(Optional.of(donation));

        assertSame(donation, clientAppService.findDonation(7L, 3L));
    }

    @Test
    void findDonationThrowsWhenDonationIsNotOwnedByClient() {
        when(donationRepository.findByIdAndClientId(7L, 3L))
                .thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> clientAppService.findDonation(7L, 3L)
        );

        assertEquals("Donation with id 7 not found", exception.getMessage());
    }

    @Test
    void deleteDonationRemovesDonation() {
        DonationEntity donation = new DonationEntity();

        clientAppService.deleteDonation(donation);

        verify(donationRepository).delete(donation);
    }
}
