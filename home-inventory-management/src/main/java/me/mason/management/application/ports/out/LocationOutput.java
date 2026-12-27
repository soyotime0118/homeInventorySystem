package me.mason.management.application.ports.out;

import me.mason.management.domain.model.Location;
import me.mason.management.domain.model.Location.LocationId;

import java.util.List;

/**
 * Output port for Location persistence.
 */
public interface LocationOutput {
    Location registerLocation(String name);

    List<Location> findAll();

    boolean existByLocationName(String name);

    boolean existsById(LocationId locationId);
}
