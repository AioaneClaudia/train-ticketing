package com.trainticket.repository;

import com.trainticket.model.Train;

import java.util.*;

/**
 * In-memory repository for trains.
 */
public class TrainRepository {
    private final Map<String, Train> trains = new LinkedHashMap<>();

    public void add(Train train) {
        trains.put(train.getId(), train);
    }

    public Optional<Train> findById(String id) {
        return Optional.ofNullable(trains.get(id));
    }

    public List<Train> findAll() {
        return new ArrayList<>(trains.values());
    }

    public boolean remove(String id) {
        return trains.remove(id) != null;
    }

    public boolean exists(String id) {
        return trains.containsKey(id);
    }
}
