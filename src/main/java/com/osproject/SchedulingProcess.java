
package com.osproject;

public class SchedulingProcess {

    private final int pid;
    private final String name;
    private final int arrivalTime;
    private final int burstTime;
    private final String criticality;

    public SchedulingProcess(int pid, String name,
                             int arrivalTime, int burstTime) {

        this(pid, name, arrivalTime, burstTime, "Medium");
    }

    public SchedulingProcess(int pid, String name,
                             int arrivalTime, int burstTime,
                             String criticality) {

        this.pid = pid;
        this.name = name;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.criticality = criticality;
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

    public String getCriticality() {
        return criticality;
    }
}
