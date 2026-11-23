package ua.kpi.modsim.b21.petri;

public record Arc(Place place, int multiplicity) {
    public Arc {
        if (multiplicity < 1) {
            throw new IllegalArgumentException("Arc multiplicity must be positive");
        }
    }
}
