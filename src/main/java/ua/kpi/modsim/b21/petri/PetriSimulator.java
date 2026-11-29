package ua.kpi.modsim.b21.petri;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PetriSimulator {
    private final List<Place> places;
    private final List<Transition> transitions;
    private final Random random;
    private final List<SimulationListener> listeners = new ArrayList<>();
    private double currentTime;
    private double observationStart;
    private double observedTime;
    private long eventCount;

    public PetriSimulator(List<Place> places, List<Transition> transitions, Random random) {
        this.places = List.copyOf(places);
        this.transitions = List.copyOf(transitions);
        this.random = random;
    }

    public void addListener(SimulationListener listener) {
        listeners.add(listener);
    }

    public void run(double modelingTime, double warmUpTime) {
        reset();
        observationStart = warmUpTime;
        boolean observing = warmUpTime <= 0;
        inputPhase();
        while (true) {
            double nextTime = nearestOutTime();
            if (nextTime > currentTime) {
                for (SimulationListener listener : listeners) {
                    listener.onStableState(currentTime);
                }
            }
            double until = Math.min(nextTime, modelingTime);
            accumulate(currentTime, until);
            if (nextTime > modelingTime) {
                currentTime = modelingTime;
                break;
            }
            currentTime = nextTime;
            if (!observing && currentTime > warmUpTime) {
                observing = true;
                places.forEach(Place::startObservation);
            }
            outputPhase();
            inputPhase();
        }
    }

    private void reset() {
        currentTime = 0;
        observedTime = 0;
        eventCount = 0;
        places.forEach(Place::reset);
        transitions.forEach(Transition::reset);
    }

    private double nearestOutTime() {
        double min = Double.POSITIVE_INFINITY;
        for (Transition transition : transitions) {
            min = Math.min(min, transition.getOutTime());
        }
        return min;
    }

    private void accumulate(double from, double to) {
        double start = Math.max(from, observationStart);
        if (to <= start) {
            return;
        }
        double duration = to - start;
        for (Place place : places) {
            place.accumulate(duration);
        }
        for (Transition transition : transitions) {
            transition.accumulate(duration);
        }
        observedTime += duration;
    }

    private void outputPhase() {
        for (Transition transition : transitions) {
            if (transition.getOutTime() == currentTime) {
                transition.actOut();
                eventCount++;
                for (SimulationListener listener : listeners) {
                    listener.onActOut(currentTime, transition);
                }
            }
        }
    }

    private void inputPhase() {
        while (true) {
            Transition chosen = chooseEnabled();
            if (chosen == null) {
                return;
            }
            chosen.actIn(currentTime);
            for (SimulationListener listener : listeners) {
                listener.onActIn(currentTime, chosen);
            }
        }
    }

    private Transition chooseEnabled() {
        List<Transition> candidates = new ArrayList<>();
        int maxPriority = Integer.MIN_VALUE;
        for (Transition transition : transitions) {
            if (!transition.isEnabled()) {
                continue;
            }
            if (transition.getPriority() > maxPriority) {
                maxPriority = transition.getPriority();
                candidates.clear();
            }
            if (transition.getPriority() == maxPriority) {
                candidates.add(transition);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        if (candidates.size() == 1) {
            return candidates.get(0);
        }
        double total = 0;
        for (Transition candidate : candidates) {
            total += candidate.getProbability();
        }
        double r = random.nextDouble() * total;
        for (Transition candidate : candidates) {
            r -= candidate.getProbability();
            if (r < 0) {
                return candidate;
            }
        }
        return candidates.get(candidates.size() - 1);
    }

    public double getCurrentTime() {
        return currentTime;
    }

    public double getObservedTime() {
        return observedTime;
    }

    public long getEventCount() {
        return eventCount;
    }
}
