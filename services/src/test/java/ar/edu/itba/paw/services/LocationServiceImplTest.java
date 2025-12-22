package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.LocationDao;
import ar.edu.itba.paw.models.db.Location;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class LocationServiceImplTest {

    @Mock
    private LocationDao locationDao;

    @InjectMocks
    private LocationServiceImpl locationService;

    // Tests for findById
    @Test
    public void testFindByIdExists() {
        int locationId = 1;
        Location location = Mockito.mock(Location.class);
        Mockito.when(locationDao.findById(locationId)).thenReturn(Optional.of(location));

        Optional<Location> result = locationService.findById(locationId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(location, result.get());
        Mockito.verify(locationDao, Mockito.times(1)).findById(locationId);
    }

    @Test
    public void testFindByIdNotExists() {
        int locationId = 1;
        Mockito.when(locationDao.findById(locationId)).thenReturn(Optional.empty());

        Optional<Location> result = locationService.findById(locationId);

        Assert.assertFalse(result.isPresent());
        Mockito.verify(locationDao, Mockito.times(1)).findById(locationId);
    }

    @Test
    public void testFindByIdWithDifferentId() {
        int locationId = 42;
        Location location = Mockito.mock(Location.class);
        Mockito.when(locationDao.findById(locationId)).thenReturn(Optional.of(location));

        Optional<Location> result = locationService.findById(locationId);

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(location, result.get());
        Mockito.verify(locationDao, Mockito.times(1)).findById(locationId);
    }

    // Tests for getAll
    @Test
    public void testGetAllWithMultipleLocations() {
        Location location1 = Mockito.mock(Location.class);
        Location location2 = Mockito.mock(Location.class);
        Location location3 = Mockito.mock(Location.class);
        List<Location> locations = Arrays.asList(location1, location2, location3);
        Mockito.when(locationDao.getAll()).thenReturn(locations);

        List<Location> result = locationService.getAll();

        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertEquals(location1, result.get(0));
        Assert.assertEquals(location2, result.get(1));
        Assert.assertEquals(location3, result.get(2));
        Mockito.verify(locationDao, Mockito.times(1)).getAll();
    }

    @Test
    public void testGetAllWithEmptyList() {
        List<Location> locations = Collections.emptyList();
        Mockito.when(locationDao.getAll()).thenReturn(locations);

        List<Location> result = locationService.getAll();

        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
        Assert.assertTrue(result.isEmpty());
        Mockito.verify(locationDao, Mockito.times(1)).getAll();
    }

    @Test
    public void testGetAllWithSingleLocation() {
        Location location = Mockito.mock(Location.class);
        List<Location> locations = Collections.singletonList(location);
        Mockito.when(locationDao.getAll()).thenReturn(locations);

        List<Location> result = locationService.getAll();

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(location, result.getFirst());
        Mockito.verify(locationDao, Mockito.times(1)).getAll();
    }
}
