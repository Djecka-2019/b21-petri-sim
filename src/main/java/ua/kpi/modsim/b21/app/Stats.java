package ua.kpi.modsim.b21.app;

import java.util.Arrays;

public record Stats(double mean, double sd, double min, double max) {
    public static Stats of(double[] values) {
        double mean = Arrays.stream(values).average().orElse(0);
        double ss = Arrays.stream(values).map(v -> (v - mean) * (v - mean)).sum();
        double sd = values.length > 1 ? Math.sqrt(ss / (values.length - 1)) : 0;
        return new Stats(mean,
                sd,
                Arrays.stream(values).min().orElse(0),
                Arrays.stream(values).max().orElse(0));
    }
}
