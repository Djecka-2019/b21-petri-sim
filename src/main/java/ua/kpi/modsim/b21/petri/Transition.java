package ua.kpi.modsim.b21.petri;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;

public class Transition {
    private final String name;
    private final DoubleSupplier delay;
    private final int priority;
    private final double probability;
    private final List<Arc> inputs = new ArrayList<>();
    private final List<Arc> outputs = new ArrayList<>();
    private double outTime = Double.POSITIVE_INFINITY;
    private double busyTimeSum;

    public Transition(String name, DoubleSupplier delay, int priority, double probability) {
        this.name = name;
        this.delay = delay;
        this.priority = priority;
        this.probability = probability;
    }

    public Transition in(Place place) {
        return in(place, 1);
    }

    public Transition in(Place place, int multiplicity) {
        inputs.add(new Arc(place, multiplicity));
        return this;
    }

    public Transition out(Place place) {
        return out(place, 1);
    }

    public Transition out(Place place, int multiplicity) {
        outputs.add(new Arc(place, multiplicity));
        return this;
    }

    public boolean isBusy() {
        return outTime != Double.POSITIVE_INFINITY;
    }

    boolean isEnabled() {
        if (isBusy()) {
            return false;
        }
        for (Arc arc : inputs) {
            if (arc.place().getMarks() < arc.multiplicity()) {
                return false;
            }
        }
        return true;
    }

    void actIn(double currentTime) {
        for (Arc arc : inputs) {
            arc.place().remove(arc.multiplicity());
        }
        double d = delay.getAsDouble();
        if (d < 0) {
            throw new IllegalStateException("Negative delay in transition " + name);
        }
        outTime = currentTime + d;
    }

    void actOut() {
        for (Arc arc : outputs) {
            arc.place().add(arc.multiplicity());
        }
        outTime = Double.POSITIVE_INFINITY;
    }

    void accumulate(double duration) {
        if (isBusy()) {
            busyTimeSum += duration;
        }
    }

    void reset() {
        outTime = Double.POSITIVE_INFINITY;
        busyTimeSum = 0;
    }

    public double getBusyTimeSum() {
        return busyTimeSum;
    }

    public String getName() {
        return name;
    }

    public int getPriority() {
        return priority;
    }

    public double getProbability() {
        return probability;
    }

    public double getOutTime() {
        return outTime;
    }
}
