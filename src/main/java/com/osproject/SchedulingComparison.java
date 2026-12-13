
package com.osproject;

import java.util.ArrayList;
import java.util.List;

public class SchedulingComparison {

    private final String algorithm;
    private final double averageWaitingTime;
    private final double averageTurnaroundTime;
    private final String executionOrder;

    public SchedulingComparison(
            String algorithm,
            List<ProcessResult> results) {

        this.algorithm = algorithm;

        double totalWaiting = 0;
        double totalTurnaround = 0;

        List<String> order = new ArrayList<>();

        for (ProcessResult result : results) {

            totalWaiting += result.getWaitingTime();
            totalTurnaround += result.getTurnaroundTime();

            order.add(result.getName());
        }

        if (results.isEmpty()) {
            averageWaitingTime = 0;
            averageTurnaroundTime = 0;
        } else {
            averageWaitingTime =
                    totalWaiting / results.size();

            averageTurnaroundTime =
                    totalTurnaround / results.size();
        }

        executionOrder = String.join(" -> ", order);
    }

    public String getAlgorithm() {
        return algorithm;
    }

    public double getAverageWaitingTime() {
        return averageWaitingTime;
    }

    public double getAverageTurnaroundTime() {
        return averageTurnaroundTime;
    }

    public String getExecutionOrder() {
        return executionOrder;
    }
}
