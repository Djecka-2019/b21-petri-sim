package ua.kpi.modsim.b21.app;

import ua.kpi.modsim.b21.model.ModelParams;
import ua.kpi.modsim.b21.model.SimulationResult;
import ua.kpi.modsim.b21.model.SwitchNodeModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

public class OptimizationExperiment {
    private static final double MODELING_TIME = 101_000;
    private static final double WARM_UP_TIME = 1_000;
    private static int runs = 20;

    record Point(double t1, double t2, Stats e, double prej1, double prej2, double u1, double u2, double up) {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        double from1 = arg(args, 0, 3.0), to1 = arg(args, 1, 7.0);
        double from2 = arg(args, 2, 3.0), to2 = arg(args, 3, 8.0);
        double step = arg(args, 4, 0.25);
        runs = (int) arg(args, 5, 20);
        List<double[]> grid = new ArrayList<>();
        for (double t1 = from1; t1 <= to1 + 1e-9; t1 += step) {
            for (double t2 = from2; t2 <= to2 + 1e-9; t2 += step) {
                grid.add(new double[]{round(t1), round(t2)});
            }
        }
        List<Point> points = grid.parallelStream().map(OptimizationExperiment::evaluate).toList();
        System.out.println("t1;t2;E;sdE;Prej1;Prej2;U1;U2;Up");
        Point best = points.get(0);
        for (Point p : points) {
            System.out.printf("%.2f;%.2f;%.5f;%.5f;%.5f;%.5f;%.5f;%.5f;%.5f%n",
                    p.t1(), p.t2(), p.e().mean(), p.e().sd(), p.prej1(), p.prej2(), p.u1(), p.u2(), p.up());
            if (p.e().mean() > best.e().mean()) {
                best = p;
            }
        }
        System.out.printf("# best: t1 = %.2f, t2 = %.2f, E = %.5f (sd %.5f)%n",
                best.t1(), best.t2(), best.e().mean(), best.e().sd());
    }

    private static Point evaluate(double[] lt) {
        ModelParams params = ModelParams.defaults().withLineTimes(lt[0], lt[1]);
        SimulationResult[] results = IntStream.rangeClosed(1, runs)
                .mapToObj(seed -> new SwitchNodeModel(params, 1000L + seed).run(MODELING_TIME, WARM_UP_TIME))
                .toArray(SimulationResult[]::new);
        double[] e = new double[runs];
        double prej1 = 0, prej2 = 0, u1 = 0, u2 = 0, up = 0;
        for (int i = 0; i < runs; i++) {
            e[i] = results[i].efficiency();
            prej1 += results[i].rejectProb1() / runs;
            prej2 += results[i].rejectProb2() / runs;
            u1 += results[i].lineUtilization1() / runs;
            u2 += results[i].lineUtilization2() / runs;
            up += results[i].processorUtilization() / runs;
        }
        return new Point(lt[0], lt[1], Stats.of(e), prej1, prej2, u1, u2, up);
    }

    private static double arg(String[] args, int i, double def) {
        return args.length > i ? Double.parseDouble(args[i]) : def;
    }

    private static double round(double v) {
        return Math.round(v * 1000) / 1000.0;
    }
}
