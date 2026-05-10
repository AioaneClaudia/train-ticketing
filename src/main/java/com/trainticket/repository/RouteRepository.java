package com.trainticket.repository;

import com.trainticket.model.Route;

import java.util.*;

/**
 * In-memory repository for routes.
 */
public class RouteRepository {
    private final Map<String, Route> routes = new LinkedHashMap<>();

    public void add(Route route) {
        routes.put(route.getId(), route);
    }

    public Optional<Route> findById(String id) {
        return Optional.ofNullable(routes.get(id));
    }

    public Optional<Route> findByName(String name) {
        return routes.values().stream()
                .filter(r -> r.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Route> findAll() {
        return new ArrayList<>(routes.values());
    }

    public boolean remove(String id) {
        return routes.remove(id) != null;
    }

    public boolean exists(String id) {
        return routes.containsKey(id);
    }
}
