package ua.kpi.modsim.b21.model;

public record ModelParams(
        double arrivalMean1, double arrivalSd1,
        double arrivalMean2, double arrivalSd2,
        int limitPerDirection,
        double processingMin, double processingMax,
        double lineTime1, double lineTime2,
        double profit1, double profit2,
        double speedUpCost1, double speedUpCost2,
        double baseLineTime1, double baseLineTime2) {

    public static ModelParams defaults() {
        return new ModelParams(6, 1, 5, 1, 3, 1, 3, 7, 8, 20, 40, 2, 4, 7, 8);
    }

    public ModelParams withLineTimes(double t1, double t2) {
        return new ModelParams(arrivalMean1, arrivalSd1, arrivalMean2, arrivalSd2, limitPerDirection,
                processingMin, processingMax, t1, t2, profit1, profit2, speedUpCost1, speedUpCost2,
                baseLineTime1, baseLineTime2);
    }

    public ModelParams withArrivals(double mean1, double sd1, double mean2, double sd2) {
        return new ModelParams(mean1, sd1, mean2, sd2, limitPerDirection,
                processingMin, processingMax, lineTime1, lineTime2, profit1, profit2, speedUpCost1, speedUpCost2,
                baseLineTime1, baseLineTime2);
    }

    public ModelParams withLimit(int limit) {
        return new ModelParams(arrivalMean1, arrivalSd1, arrivalMean2, arrivalSd2, limit,
                processingMin, processingMax, lineTime1, lineTime2, profit1, profit2, speedUpCost1, speedUpCost2,
                baseLineTime1, baseLineTime2);
    }

    public ModelParams withProcessing(double min, double max) {
        return new ModelParams(arrivalMean1, arrivalSd1, arrivalMean2, arrivalSd2, limitPerDirection,
                min, max, lineTime1, lineTime2, profit1, profit2, speedUpCost1, speedUpCost2,
                baseLineTime1, baseLineTime2);
    }

    public int inputBufferCapacity() {
        return 2 * limitPerDirection;
    }

    public double speedUp1() {
        return baseLineTime1 - lineTime1;
    }

    public double speedUp2() {
        return baseLineTime2 - lineTime2;
    }
}
