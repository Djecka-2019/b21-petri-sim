package ua.kpi.modsim.b21.app;

import ua.kpi.modsim.b21.model.ModelParams;
import ua.kpi.modsim.b21.model.SimulationResult;
import ua.kpi.modsim.b21.model.SwitchNodeModel;
import ua.kpi.modsim.b21.petri.SimulationListener;

import java.util.Locale;

public class Main {
    private static final double MODELING_TIME = 1_000_000;
    private static final double WARM_UP_TIME = 0;
    private static final long SEED = 1;

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        ModelParams params = ModelParams.defaults();
        SwitchNodeModel model = new SwitchNodeModel(params, SEED);
        int[] violations = {0};
        model.addListener(new SimulationListener() {
            @Override
            public void onStableState(double time) {
                if (!model.invariantsHold()) {
                    violations[0]++;
                }
            }
        });
        long start = System.nanoTime();
        SimulationResult result = model.run(MODELING_TIME, WARM_UP_TIME);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("Message switching node, stochastic Petri net model%n");
        System.out.printf("Line times t1 = %.1f us, t2 = %.1f us, modeling time = %.0f us%n%n",
                params.lineTime1(), params.lineTime2(), MODELING_TIME);
        System.out.println(result.report());
        System.out.printf("Invariant violations:              %d%n", violations[0]);
        System.out.printf("Run time, ms:                      %d%n", elapsedMs);
    }
}
