package ua.kpi.modsim.b21.petri;

public interface SimulationListener {
    default void onActIn(double time, Transition transition) {
    }

    default void onActOut(double time, Transition transition) {
    }

    default void onStableState(double time) {
    }
}
