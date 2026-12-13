
package com.osproject;

public class ProcessInfo {

    private final String name;
    private final int pid;
    private final double cpuUsage;

    public ProcessInfo(String name, int pid, double cpuUsage) {
        this.name = name;
        this.pid = pid;
        this.cpuUsage = cpuUsage;
    }

    public String getName() {
        return name;
    }

    public int getPid() {
        return pid;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }
}
