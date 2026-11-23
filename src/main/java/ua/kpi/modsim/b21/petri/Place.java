package ua.kpi.modsim.b21.petri;

public class Place {
    private final String name;
    private final int initialMarks;
    private int marks;
    private double markTimeIntegral;

    public Place(String name, int initialMarks) {
        this.name = name;
        this.initialMarks = initialMarks;
        this.marks = initialMarks;
    }

    public String getName() {
        return name;
    }

    public int getMarks() {
        return marks;
    }

    void add(int count) {
        marks += count;
    }

    void remove(int count) {
        if (marks < count) {
            throw new IllegalStateException("Not enough marks in place " + name);
        }
        marks -= count;
    }

    void accumulate(double duration) {
        markTimeIntegral += marks * duration;
    }

    void resetStatistics() {
        markTimeIntegral = 0;
    }

    void reset() {
        marks = initialMarks;
        markTimeIntegral = 0;
    }

    public double getMarkTimeIntegral() {
        return markTimeIntegral;
    }
}
