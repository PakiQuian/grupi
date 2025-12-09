package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.LocationDao;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class LocationServiceImplTest {

    private static final int LOCATION_ID = 1;
    private static final String LOCATION_NAME = "Buenos Aires";

    @InjectMocks
    private LocationServiceImpl locationService;

    @Mock
    private LocationDao locationDao;

    private Location mockLocation;

    @Before
    public void setUp() {
        mockLocation = new Location(LOCATION_ID, LOCATION_NAME);
    }

    @Test
    public void testFindById() {
        when(locationDao.findById(LOCATION_ID)).thenReturn(Optional.of(mockLocation));

        Optional<Location> result = locationService.findById(LOCATION_ID);

        assertTrue(result.isPresent());
        assertEquals(mockLocation, result.get());
        verify(locationDao, times(1)).findById(LOCATION_ID);
    }

    @Test
    public void testFindByIdNotFound() {
        when(locationDao.findById(LOCATION_ID)).thenReturn(Optional.empty());

        Optional<Location> result = locationService.findById(LOCATION_ID);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetAll() {
        List<Location> locations = Collections.singletonList(mockLocation);
        when(locationDao.getAll()).thenReturn(locations);

        List<Location> result = locationService.getAll();

        assertEquals(1, result.size());
        assertEquals(mockLocation, result.getFirst());
        verify(locationDao, times(1)).getAll();
    }

    @Test
    public void testFilter() {
        QueryArguments conditions = new QueryArguments();
        List<Location> locations = Collections.singletonList(mockLocation);
        when(locationDao.filter(conditions)).thenReturn(locations);

        List<Location> result = locationService.filter(conditions);

        assertEquals(1, result.size());
        assertEquals(mockLocation, result.getFirst());
        verify(locationDao, times(1)).filter(conditions);
    }

}

