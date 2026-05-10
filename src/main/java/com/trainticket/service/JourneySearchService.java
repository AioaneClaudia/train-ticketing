package com.trainticket.service;

import com.trainticket.model.*;
import com.trainticket.repository.TrainRepository;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Finds possible journeys between two stations.
 * Supports direct connections and single-changeover connections.
 */
public class JourneySearchService {

    private final TrainRepository trainRepository;

    public JourneySearchService(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    /**
     * Finds all possible journeys between fromStationId and toStationId.
     * Checks direct trains first, then single-changeover options.
     */
    public List<JourneyOption> findJourneys(String fromStationId, String toStationId) {
        List<JourneyOption> results = new ArrayList<>();

        // 1. Direct trains
        results.addAll(findDirectJourneys(fromStationId, toStationId));

        // 2. Single-changeover journeys
        results.addAll(findOneChangeoverJourneys(fromStationId, toStationId));

        return results;
    }

    private List<JourneyOption> findDirectJourneys(String fromStationId, String toStationId) {
        List<JourneyOption> options = new ArrayList<>();
        for (Train train : trainRepository.findAll()) {
            if (train.getRoute().connectsInOrder(fromStationId, toStationId)) {
                LocalTime dep = train.getEffectiveDepartureTime(fromStationId);
                LocalTime arr = train.getEffectiveArrivalTime(toStationId);

                Station from = train.getRoute().getStopForStation(fromStationId).get().getStation();
                Station to = train.getRoute().getStopForStation(toStationId).get().getStation();

                JourneyOption option = new JourneyOption();
                option.addLeg(new JourneyOption.Leg(train, from, to, dep, arr));
                options.add(option);
            }
        }
        return options;
    }

    private List<JourneyOption> findOneChangeoverJourneys(String fromStationId, String toStationId) {
        List<JourneyOption> options = new ArrayList<>();

        List<Train> allTrains = trainRepository.findAll();

        for (Train firstTrain : allTrains) {
            // firstTrain must serve fromStation
            if (!firstTrain.getRoute().servesStation(fromStationId)) continue;

            // Iterate over stops reachable after fromStation as candidate changeover stations
            List<RouteStop> firstRouteStops = firstTrain.getRoute().getStops();
            int fromIdx = indexOfStation(firstRouteStops, fromStationId);
            if (fromIdx < 0) continue;

            for (int i = fromIdx + 1; i < firstRouteStops.size(); i++) {
                String changeoverId = firstRouteStops.get(i).getStation().getId();
                if (changeoverId.equals(toStationId)) continue; // direct, already handled

                // Look for a second train from changeover to destination
                for (Train secondTrain : allTrains) {
                    if (secondTrain.getId().equals(firstTrain.getId())) continue;
                    if (!secondTrain.getRoute().connectsInOrder(changeoverId, toStationId)) continue;

                    // Check that connection time is feasible (arrival of first leg < departure of second)
                    LocalTime firstArr = firstTrain.getEffectiveArrivalTime(changeoverId);
                    LocalTime secondDep = secondTrain.getEffectiveDepartureTime(changeoverId);

                    if (firstArr == null || secondDep == null) continue;
                    if (!secondDep.isAfter(firstArr)) continue; // No time to connect

                    Station from = firstTrain.getRoute().getStopForStation(fromStationId).get().getStation();
                    Station changeover = firstTrain.getRoute().getStopForStation(changeoverId).get().getStation();
                    Station to = secondTrain.getRoute().getStopForStation(toStationId).get().getStation();

                    LocalTime firstDep = firstTrain.getEffectiveDepartureTime(fromStationId);
                    LocalTime secondArr = secondTrain.getEffectiveArrivalTime(toStationId);

                    JourneyOption option = new JourneyOption();
                    option.addLeg(new JourneyOption.Leg(firstTrain, from, changeover, firstDep, firstArr));
                    option.addLeg(new JourneyOption.Leg(secondTrain, changeover, to, secondDep, secondArr));
                    options.add(option);
                }
            }
        }
        return options;
    }

    private int indexOfStation(List<RouteStop> stops, String stationId) {
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i).getStation().getId().equals(stationId)) return i;
        }
        return -1;
    }
}
