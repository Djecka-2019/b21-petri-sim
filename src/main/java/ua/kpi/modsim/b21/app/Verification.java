package ua.kpi.modsim.b21.app;

import ua.kpi.modsim.b21.model.ModelParams;
import ua.kpi.modsim.b21.model.SimulationResult;
import ua.kpi.modsim.b21.model.SwitchNodeModel;
import ua.kpi.modsim.b21.petri.SimulationListener;

import java.util.List;
import java.util.Locale;

public class Verification {
    private static final double MODELING_TIME = 1_000_000;
    private static final long SEED = 1;

    record Scenario(String name, ModelParams params) {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        ModelParams base = ModelParams.defaults();
        List<Scenario> scenarios = List.of(
                new Scenario("1 base", base),
                new Scenario("2 fast lines", base.withLineTimes(1, 1)),
                new Scenario("3 lines = arrivals", base.withLineTimes(6, 5)),
                new Scenario("4 limit 1", base.withLimit(1)),
                new Scenario("5 limit 20", base.withLimit(20)),
                new Scenario("6 rare arrivals", base.withArrivals(12, 1, 10, 1)),
                new Scenario("7 slow processor", base.withProcessing(5, 7)),
                new Scenario("8 deterministic arrivals", base.withArrivals(6, 0, 5, 0)));

        System.out.println("scenario;mean1;sd1;mean2;sd2;L;procMin;procMax;t1;t2;"
                + "Prej1;Prej2;Up;U1;U2;Qin;Qout1;Qout2;M1;M2;W1;W2;thr1;thr2;U1check;U2check;E;violations");
        for (Scenario scenario : scenarios) {
            ModelParams p = scenario.params();
            SwitchNodeModel model = new SwitchNodeModel(p, SEED);
            int[] violations = {0};
            model.addListener(new SimulationListener() {
                @Override
                public void onStableState(double time) {
                    if (!model.invariantsHold()) {
                        violations[0]++;
                    }
                }
            });
            SimulationResult r = model.run(MODELING_TIME, 0);
            double thr1 = r.transmitted1() / r.observedTime();
            double thr2 = r.transmitted2() / r.observedTime();
            System.out.printf("%s;%.1f;%.1f;%.1f;%.1f;%d;%.1f;%.1f;%.1f;%.1f;"
                            + "%.4f;%.4f;%.4f;%.4f;%.4f;%.4f;%.4f;%.4f;%.4f;%.4f;%.3f;%.3f;%.4f;%.4f;%.4f;%.4f;%.4f;%d%n",
                    scenario.name(), p.arrivalMean1(), p.arrivalSd1(), p.arrivalMean2(), p.arrivalSd2(),
                    p.limitPerDirection(), p.processingMin(), p.processingMax(), p.lineTime1(), p.lineTime2(),
                    r.rejectProb1(), r.rejectProb2(), r.processorUtilization(), r.lineUtilization1(),
                    r.lineUtilization2(), r.meanInputBuffer(), r.meanOutputBuffer1(), r.meanOutputBuffer2(),
                    r.meanInSystem1(), r.meanInSystem2(), r.meanTimeInSystem1(), r.meanTimeInSystem2(),
                    thr1, thr2, p.lineTime1() * thr1, p.lineTime2() * thr2, r.efficiency(), violations[0]);
        }
    }
}
