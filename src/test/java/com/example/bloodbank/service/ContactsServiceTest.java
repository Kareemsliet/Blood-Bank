package com.example.bloodbank.service;

import com.example.bloodbank.entity.ContactEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.ContactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContactsServiceTest {

    private ContactRepository contactRepository;
    private ContactsService contactsService;

    @BeforeEach
    void setUp() {
        contactRepository = mock(ContactRepository.class);
        contactsService = new ContactsService(contactRepository);
    }

    @Test
    void findByIdReturnsContactWhenFound() {
        ContactEntity contact = new ContactEntity();
        when(contactRepository.findById(7L)).thenReturn(Optional.of(contact));

        assertSame(contact, contactsService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenContactDoesNotExist() {
        when(contactRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> contactsService.findById(7L)
        );

        assertEquals("Contact with id 7 not found", exception.getMessage());
    }
}
