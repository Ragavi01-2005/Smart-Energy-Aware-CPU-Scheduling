
package com.osproject;

public class ProcessResult {

    private final int pid;
    private final String name;
    private final int arrivalTime;
    private final int burstTime;
    private final int completionTime;
    private final int waitingTime;
    private final int turnaroundTime;

    public ProcessResult(int pid, String name,
                         int arrivalTime, int burstTime,
                         int completionTime, int waitingTime,
                         int turnaroundTime) {

        this.pid = pid;
        this.name = name;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.completionTime = completionTime;
        this.waitingTime = waitingTime;
        this.turnaroundTime = turnaroundTime;
    }

    public int getPid() {
        return pid;
    }

    public String getName() {
        return name;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getCompletionTime() {
        return completionTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }
}
