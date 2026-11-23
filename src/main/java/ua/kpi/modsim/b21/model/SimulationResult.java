package ua.kpi.modsim.b21.model;

public record SimulationResult(
        double observedTime,
        long arrived1, long arrived2,
        long rejected1, long rejected2,
        long transmitted1, long transmitted2,
        double rejectProb1, double rejectProb2,
        double meanInSystem1, double meanInSystem2,
        double meanInputBuffer,
        double meanOutputBuffer1, double meanOutputBuffer2,
        double processorUtilization,
        double lineUtilization1, double lineUtilization2,
        double meanTimeInSystem1, double meanTimeInSystem2,
        double profitRate, double costRate, double efficiency,
        long events) {

    public String report() {
        return String.format("""
                        Observed time, us:                 %.1f
                        Arrived (dir 1 / dir 2):           %d / %d
                        Rejected (dir 1 / dir 2):          %d / %d
                        Transmitted (dir 1 / dir 2):       %d / %d
                        Reject probability (1 / 2):        %.4f / %.4f
                        Mean messages in node (1 / 2):     %.4f / %.4f
                        Mean input buffer length:          %.4f
                        Mean output buffer length (1 / 2): %.4f / %.4f
                        Processor utilization:             %.4f
                        Line utilization (1 / 2):          %.4f / %.4f
                        Mean time in node, us (1 / 2):     %.4f / %.4f
                        Profit rate D, units/us:           %.4f
                        Cost rate S, units/us:             %.4f
                        Efficiency E, units/us:            %.4f
                        Events processed:                  %d""",
                observedTime, arrived1, arrived2, rejected1, rejected2, transmitted1, transmitted2,
                rejectProb1, rejectProb2, meanInSystem1, meanInSystem2, meanInputBuffer,
                meanOutputBuffer1, meanOutputBuffer2, processorUtilization, lineUtilization1, lineUtilization2,
                meanTimeInSystem1, meanTimeInSystem2, profitRate, costRate, efficiency, events);
    }
}
