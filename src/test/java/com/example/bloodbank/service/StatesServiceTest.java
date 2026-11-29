package com.example.bloodbank.service;

import com.example.bloodbank.dto.request.StateRequest;
import com.example.bloodbank.entity.CityEntity;
import com.example.bloodbank.entity.StateEntity;
import com.example.bloodbank.exception.NotFoundIDException;
import com.example.bloodbank.repository.StateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StatesServiceTest {

    private StateRepository stateRepository;
    private StatesService statesService;

    @BeforeEach
    void setUp() {
        stateRepository = mock(StateRepository.class);
        statesService = new StatesService(stateRepository);
    }

    @Test
    void findByIdReturnsStateWhenFound() {
        StateEntity state = new StateEntity();
        when(stateRepository.findById(7L)).thenReturn(Optional.of(state));

        assertSame(state, statesService.findById(7L));
    }

    @Test
    void findByIdThrowsWhenStateDoesNotExist() {
        when(stateRepository.findById(7L)).thenReturn(Optional.empty());

        NotFoundIDException exception = assertThrows(
                NotFoundIDException.class,
                () -> statesService.findById(7L)
        );

        assertEquals("State with id 7 not found", exception.getMessage());
    }

    @Test
    void createSavesStateWithNameAndCreationTime() {
        StateRequest request = new StateRequest();
        request.setName("California");
        when(stateRepository.save(any(StateEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        statesService.create(request);

        var savedState = org.mockito.ArgumentCaptor.forClass(StateEntity.class);
        verify(stateRepository).save(savedState.capture());
        assertEquals("California", savedState.getValue().getName());
        assertNotNull(savedState.getValue().getCreatedAt());
    }

    @Test
    void deleteDoesNotRemoveStateWhenItHasCities() {
        StateEntity state = new StateEntity();
        state.setCities(List.of(new CityEntity()));

        assertFalse(statesService.delete(state));

        verify(stateRepository, never()).delete(state);
    }
}
