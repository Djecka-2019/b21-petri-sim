package ua.kpi.modsim.b21.app;

import ua.kpi.modsim.b21.model.ModelParams;
import ua.kpi.modsim.b21.model.SwitchNodeModel;
import ua.kpi.modsim.b21.petri.Place;
import ua.kpi.modsim.b21.petri.SimulationListener;
import ua.kpi.modsim.b21.petri.Transition;

import java.util.Locale;
import java.util.stream.Collectors;

public class EventProtocol {
    private static final double MODELING_TIME = 40;
    private static final long SEED = 1;

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        SwitchNodeModel model = new SwitchNodeModel(ModelParams.defaults(), SEED);
        String header = model.keyPlaces().stream().map(Place::getName).collect(Collectors.joining(" "));
        System.out.printf("%-9s %-4s %-5s %-9s %s%n", "time", "act", "trans", "out time", header);
        model.addListener(new SimulationListener() {
            @Override
            public void onActIn(double time, Transition transition) {
                print(time, "in", transition, transition.getOutTime());
            }

            @Override
            public void onActOut(double time, Transition transition) {
                print(time, "out", transition, Double.NaN);
            }

            private void print(double time, String act, Transition transition, double outTime) {
                String marks = model.keyPlaces().stream()
                        .map(p -> String.format("%" + p.getName().length() + "d", p.getMarks()))
                        .collect(Collectors.joining(" "));
                String out = Double.isNaN(outTime) ? "" : String.format("%.3f", outTime);
                System.out.printf("%-9.3f %-4s %-5s %-9s %s%n", time, act, transition.getName(), out, marks);
            }
        });
        model.run(MODELING_TIME, 0);
    }
}
