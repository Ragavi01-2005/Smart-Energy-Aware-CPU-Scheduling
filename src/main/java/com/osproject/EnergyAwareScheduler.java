
package com.osproject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EnergyAwareScheduler {

    private static final double LOW_BATTERY_LIMIT = 20.0;

    public List<ProcessResult> calculateResults(
            List<SchedulingProcess> processes,
            double batteryPercentage) {

        if (batteryPercentage < 0 || batteryPercentage > 100) {
            throw new IllegalArgumentException(
                    "Battery percentage must be between 0 and 100");
        }

        List<SchedulingProcess> sortedProcesses =
                new ArrayList<>(processes);

        if (batteryPercentage <= LOW_BATTERY_LIMIT) {

            sortedProcesses.sort(
                    Comparator
                            .comparingInt(this::getPriority)
                            .thenComparingInt(
                                    SchedulingProcess::getArrivalTime)
                            .thenComparingInt(
                                    SchedulingProcess::getPid)
            );

        } else {

            sortedProcesses.sort(
                    Comparator
                            .comparingInt(
                                    SchedulingProcess::getArrivalTime)
                            .thenComparingInt(
                                    SchedulingProcess::getPid)
            );
        }

        List<ProcessResult> results = new ArrayList<>();

        int currentTime = 0;

        for (SchedulingProcess process : sortedProcesses) {

            if (currentTime < process.getArrivalTime()) {
                currentTime = process.getArrivalTime();
            }

            int waitingTime =
                    currentTime - process.getArrivalTime();

            int completionTime =
                    currentTime + process.getBurstTime();

            int turnaroundTime =
                    completionTime - process.getArrivalTime();

            results.add(new ProcessResult(
                    process.getPid(),
                    process.getName(),
                    process.getArrivalTime(),
                    process.getBurstTime(),
                    completionTime,
                    waitingTime,
                    turnaroundTime
            ));

            currentTime = completionTime;
        }

        return results;
    }

    private int getPriority(SchedulingProcess process) {

        switch (process.getCriticality().toLowerCase()) {

            case "high":
                return 1;

            case "medium":
                return 2;

            case "low":
                return 3;

            default:
                return 4;
        }
    }
}
