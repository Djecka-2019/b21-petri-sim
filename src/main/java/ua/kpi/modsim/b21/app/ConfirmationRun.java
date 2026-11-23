package ua.kpi.modsim.b21.app;

import ua.kpi.modsim.b21.model.ModelParams;
import ua.kpi.modsim.b21.model.SimulationResult;
import ua.kpi.modsim.b21.model.SwitchNodeModel;

import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;

public class ConfirmationRun {
    private static final double MODELING_TIME = 101_000;
    private static final double WARM_UP_TIME = 1_000;
    private static final int RUNS = 100;
    private static final long SEED_BASE = 5000;
    private static final double T_95 = 1.984;
    private static final double[][] LINE_TIMES = {{7, 8}, {6.05, 5.15}};

    record Metric(String name, ToDoubleFunction<SimulationResult> value) {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        List<Metric> metrics = List.of(
                new Metric("Prej1", SimulationResult::rejectProb1),
                new Metric("Prej2", SimulationResult::rejectProb2),
                new Metric("thr1", r -> r.transmitted1() / r.observedTime()),
                new Metric("thr2", r -> r.transmitted2() / r.observedTime()),
                new Metric("M1", SimulationResult::meanInSystem1),
                new Metric("M2", SimulationResult::meanInSystem2),
                new Metric("Qin", SimulationResult::meanInputBuffer),
                new Metric("Qout1", SimulationResult::meanOutputBuffer1),
                new Metric("Qout2", SimulationResult::meanOutputBuffer2),
                new Metric("Up", SimulationResult::processorUtilization),
                new Metric("U1", SimulationResult::lineUtilization1),
                new Metric("U2", SimulationResult::lineUtilization2),
                new Metric("W1", SimulationResult::meanTimeInSystem1),
                new Metric("W2", SimulationResult::meanTimeInSystem2),
                new Metric("D", SimulationResult::profitRate),
                new Metric("S", SimulationResult::costRate),
                new Metric("E", SimulationResult::efficiency));
        System.out.println("t1;t2;metric;mean;halfWidth");
        for (double[] lt : LINE_TIMES) {
            ModelParams params = ModelParams.defaults().withLineTimes(lt[0], lt[1]);
            List<SimulationResult> results = IntStream.rangeClosed(1, RUNS).parallel()
                    .mapToObj(i -> new SwitchNodeModel(params, SEED_BASE + i).run(MODELING_TIME, WARM_UP_TIME))
                    .toList();
            for (Metric metric : metrics) {
                Stats s = Stats.of(results.stream().mapToDouble(metric.value()).toArray());
                System.out.printf("%.2f;%.2f;%s;%.6f;%.6f%n",
                        lt[0], lt[1], metric.name(), s.mean(), T_95 * s.sd() / Math.sqrt(RUNS));
            }
        }
    }
}
