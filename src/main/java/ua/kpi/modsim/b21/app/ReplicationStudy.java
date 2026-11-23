package ua.kpi.modsim.b21.app;

import ua.kpi.modsim.b21.model.ModelParams;
import ua.kpi.modsim.b21.model.SwitchNodeModel;

import java.util.Locale;
import java.util.stream.IntStream;

public class ReplicationStudy {
    private static final double MODELING_TIME = 101_000;
    private static final double WARM_UP_TIME = 1_000;
    private static final int RUNS = 100;
    private static final double[][] LINE_TIMES = {{7, 8}, {6, 5}, {5, 4}};

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        System.out.println("t1;t2;mean;sd;min;max");
        for (double[] lt : LINE_TIMES) {
            ModelParams params = ModelParams.defaults().withLineTimes(lt[0], lt[1]);
            double[] values = IntStream.rangeClosed(1, RUNS).parallel()
                    .mapToDouble(seed -> new SwitchNodeModel(params, 1000L + seed)
                            .run(MODELING_TIME, WARM_UP_TIME).efficiency())
                    .toArray();
            Stats s = Stats.of(values);
            System.out.printf("%.1f;%.1f;%.5f;%.5f;%.5f;%.5f%n", lt[0], lt[1], s.mean(), s.sd(), s.min(), s.max());
        }
    }
}
