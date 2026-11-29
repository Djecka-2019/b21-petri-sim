package ua.kpi.modsim.b21.model;

import ua.kpi.modsim.b21.petri.PetriSimulator;
import ua.kpi.modsim.b21.petri.Place;
import ua.kpi.modsim.b21.petri.SimulationListener;
import ua.kpi.modsim.b21.petri.Transition;

import java.util.List;
import java.util.Random;

public class SwitchNodeModel {
    private final ModelParams params;
    private final PetriSimulator simulator;

    final Place p1, p2, p3, p4, p5, p6, p7;
    final Place p8, p9, p10, p11, p12, p13, p14;
    final Place p15, p16;
    final Transition t1, t2, t3, t4, t5;
    final Transition t6, t7, t8, t9, t10;

    public SwitchNodeModel(ModelParams params, long seed) {
        this.params = params;
        Random random = new Random(seed);
        RandomValues rv = new RandomValues(random);
        int limit = params.limitPerDirection();

        p1 = new Place("P1", 0);
        p2 = new Place("P2", 0);
        p3 = new Place("P3", limit);
        p4 = new Place("P4", 0);
        p5 = new Place("P5", 0);
        p6 = new Place("P6", 0);
        p7 = new Place("P7", 0);
        p8 = new Place("P8", 0);
        p9 = new Place("P9", 0);
        p10 = new Place("P10", limit);
        p11 = new Place("P11", 0);
        p12 = new Place("P12", 0);
        p13 = new Place("P13", 0);
        p14 = new Place("P14", 0);
        p15 = new Place("P15", params.inputBufferCapacity());
        p16 = new Place("P16", 1);

        t1 = new Transition("T1", () -> rv.normal(params.arrivalMean1(), params.arrivalSd1()), 0, 1.0)
                .out(p1).out(p2);
        t2 = new Transition("T2", () -> 0.0, 1, 1.0).in(p2).in(p3).in(p15).out(p4);
        t3 = new Transition("T3", () -> 0.0, 0, 1.0).in(p2).out(p6);
        t4 = new Transition("T4", () -> rv.uniform(params.processingMin(), params.processingMax()), 0, 0.5)
                .in(p4).in(p16).out(p5).out(p15).out(p16);
        t5 = new Transition("T5", params::lineTime1, 0, 1.0).in(p5).out(p3).out(p7);

        t6 = new Transition("T6", () -> rv.normal(params.arrivalMean2(), params.arrivalSd2()), 0, 1.0)
                .out(p8).out(p9);
        t7 = new Transition("T7", () -> 0.0, 1, 1.0).in(p9).in(p10).in(p15).out(p11);
        t8 = new Transition("T8", () -> 0.0, 0, 1.0).in(p9).out(p13);
        t9 = new Transition("T9", () -> rv.uniform(params.processingMin(), params.processingMax()), 0, 0.5)
                .in(p11).in(p16).out(p12).out(p15).out(p16);
        t10 = new Transition("T10", params::lineTime2, 0, 1.0).in(p12).out(p10).out(p14);

        simulator = new PetriSimulator(
                List.of(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16),
                List.of(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10),
                random);
    }

    public void addListener(SimulationListener listener) {
        simulator.addListener(listener);
    }

    public SimulationResult run(double modelingTime, double warmUpTime) {
        simulator.run(modelingTime, warmUpTime);
        return collect();
    }

    private SimulationResult collect() {
        double obs = simulator.getObservedTime();
        int limit = params.limitPerDirection();
        long in1 = p1.getIncrement();
        long in2 = p8.getIncrement();
        long rej1 = p6.getIncrement();
        long rej2 = p13.getIncrement();
        long out1 = p7.getIncrement();
        long out2 = p14.getIncrement();
        double m1 = limit - p3.getMarkTimeSum() / obs;
        double m2 = limit - p10.getMarkTimeSum() / obs;
        double qIn = (p4.getMarkTimeSum() + p11.getMarkTimeSum()) / obs;
        double qOut1 = p5.getMarkTimeSum() / obs;
        double qOut2 = p12.getMarkTimeSum() / obs;
        double uP = 1 - p16.getMarkTimeSum() / obs;
        double u1 = t5.getBusyTimeSum() / obs;
        double u2 = t10.getBusyTimeSum() / obs;
        long acc1 = in1 - rej1;
        long acc2 = in2 - rej2;
        double w1 = acc1 == 0 ? 0 : m1 * obs / acc1;
        double w2 = acc2 == 0 ? 0 : m2 * obs / acc2;
        double d = (params.profit1() * out1 + params.profit2() * out2) / obs;
        double s = (params.speedUpCost1() * params.speedUp1() * out1
                + params.speedUpCost2() * params.speedUp2() * out2) / obs;
        return new SimulationResult(obs, in1, in2, rej1, rej2, out1, out2,
                in1 == 0 ? 0 : (double) rej1 / in1, in2 == 0 ? 0 : (double) rej2 / in2,
                m1, m2, qIn, qOut1, qOut2, uP, u1, u2, w1, w2, d, s, d - s,
                simulator.getEventCount());
    }

    public ModelParams getParams() {
        return params;
    }

    public List<Place> keyPlaces() {
        return List.of(p3, p4, p5, p10, p11, p12, p15, p16, p1, p6, p7, p8, p13, p14);
    }

    public boolean invariantsHold() {
        int limit = params.limitPerDirection();
        boolean dir1 = p3.getMarks() + p4.getMarks() + p5.getMarks() + busy(t4) + busy(t5) == limit;
        boolean dir2 = p10.getMarks() + p11.getMarks() + p12.getMarks() + busy(t9) + busy(t10) == limit;
        boolean inputBuffer = p15.getMarks() + p4.getMarks() + p11.getMarks() + busy(t4) + busy(t9)
                == params.inputBufferCapacity();
        boolean processor = p16.getMarks() + busy(t4) + busy(t9) == 1;
        boolean balance1 = p1.getMarks() == p2.getMarks() + p6.getMarks() + p7.getMarks() + limit - p3.getMarks();
        boolean balance2 = p8.getMarks() == p9.getMarks() + p13.getMarks() + p14.getMarks() + limit - p10.getMarks();
        return dir1 && dir2 && inputBuffer && processor && balance1 && balance2;
    }

    private static int busy(Transition transition) {
        return transition.isBusy() ? 1 : 0;
    }
}
