package ua.kpi.modsim.b21.app;

import ua.kpi.modsim.b21.model.ModelParams;
import ua.kpi.modsim.b21.model.SimulationResult;
import ua.kpi.modsim.b21.model.SwitchNodeModel;

import java.util.Locale;

public class TransientStudy {
    private static final double[] TIMES = {
            50, 100, 200, 300, 500, 750, 1000, 1500, 2000, 3000, 5000, 7500,
            10000, 15000, 20000, 30000, 50000, 75000, 100000};
    private static final int RUNS = 5;
    private static final double[] WARM_UPS = {0, 1000};
    private static final double[][] LINE_TIMES = {{7, 8}, {6, 5}};

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        System.out.println("warmup;t1;t2;run;time;E;Prej1;Prej2");
        for (double warmUp : WARM_UPS) {
            for (double[] lt : LINE_TIMES) {
                ModelParams params = ModelParams.defaults().withLineTimes(lt[0], lt[1]);
                for (int run = 1; run <= RUNS; run++) {
                    for (double time : TIMES) {
                        SimulationResult r = new SwitchNodeModel(params, run).run(warmUp + time, warmUp);
                        System.out.printf("%.0f;%.1f;%.1f;%d;%.0f;%.5f;%.5f;%.5f%n",
                                warmUp, lt[0], lt[1], run, time, r.efficiency(), r.rejectProb1(), r.rejectProb2());
                    }
                }
            }
        }
    }
}
