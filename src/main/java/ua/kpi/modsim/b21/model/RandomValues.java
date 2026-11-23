package ua.kpi.modsim.b21.model;

import java.util.Random;

public final class RandomValues {
    private final Random random;

    public RandomValues(Random random) {
        this.random = random;
    }

    public double normal(double mean, double sd) {
        double value;
        do {
            value = mean + sd * random.nextGaussian();
        } while (value < 0);
        return value;
    }

    public double uniform(double min, double max) {
        return min + (max - min) * random.nextDouble();
    }
}
