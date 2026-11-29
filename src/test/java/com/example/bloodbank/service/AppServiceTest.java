package com.example.bloodbank.service;

import com.example.bloodbank.dto.BlogDto;
import com.example.bloodbank.dto.DonationDto;
import com.example.bloodbank.dto.response.PaginationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class AppServiceTest {

    private BlogsService blogsService;
    private DonationsService donationsService;
    private AppService appService;

    @BeforeEach
    void setUp() {
        blogsService = mock(BlogsService.class);
        BlogCategoriesService blogCategoriesService = mock(BlogCategoriesService.class);
        StatesService statesService = mock(StatesService.class);
        CitiesService citiesService = mock(CitiesService.class);
        donationsService = mock(DonationsService.class);
        appService = new AppService(
                blogsService,
                blogCategoriesService,
                statesService,
                citiesService,
                donationsService
        );
    }

    @Test
    void getBlogsDelegatesToBlogsService() {
        PaginationResponse expected = new PaginationResponse(
                List.of(), 1, 0, false, false, 0
        );
        when(blogsService.getPagination(2, "donate")).thenReturn(expected);

        assertSame(expected, appService.getBlogs(2, "donate"));
    }

    @Test
    void getBlogDelegatesToBlogsService() {
        BlogDto expected = mock(BlogDto.class);
        when(blogsService.getById(7L)).thenReturn(expected);

        assertSame(expected, appService.getBlog(7L));
    }

    @Test
    void getDonationsDelegatesToPublicPagination() {
        PaginationResponse expected = new PaginationResponse(
                List.of(), 1, 0, false, false, 0
        );
        when(donationsService.getPublicPagination(1)).thenReturn(expected);

        assertSame(expected, appService.getDonations(1));
    }

    @Test
    void getDonationDelegatesToDonationsService() {
        DonationDto expected = mock(DonationDto.class);
        when(donationsService.getById(7L)).thenReturn(expected);

        assertSame(expected, appService.getDonation(7L));
    }
}
