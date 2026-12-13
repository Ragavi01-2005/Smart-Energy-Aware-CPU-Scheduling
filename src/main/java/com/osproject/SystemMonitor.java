
package com.osproject;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.PowerSource;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class SystemMonitor {

    private final SystemInfo systemInfo = new SystemInfo();
    private final CentralProcessor processor;
    private final GlobalMemory memory;
    private final OperatingSystem operatingSystem;

    private final Map<Integer, OSProcess> previousProcesses =
            new HashMap<>();

    public SystemMonitor() {
        processor = systemInfo.getHardware().getProcessor();
        memory = systemInfo.getHardware().getMemory();
        operatingSystem = systemInfo.getOperatingSystem();
    }

    public double getCpuUsage() {
        long[] oldTicks = processor.getSystemCpuLoadTicks();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 0;
        }

        return processor.getSystemCpuLoadBetweenTicks(oldTicks) * 100;
    }

    public double getRamUsage() {
        long total = memory.getTotal();
        long available = memory.getAvailable();

        return ((double) (total - available) / total) * 100;
    }

    public double getRamUsedGB() {
        long used = memory.getTotal() - memory.getAvailable();
        return used / (1024.0 * 1024 * 1024);
    }

    public double getRamTotalGB() {
        return memory.getTotal() / (1024.0 * 1024 * 1024);
    }

    public double getBatteryPercentage() {
        List<PowerSource> batteries =
                systemInfo.getHardware().getPowerSources();

        if (batteries.isEmpty()) {
            return -1;
        }

        return batteries.get(0).getRemainingCapacityPercent() * 100;
    }

    public String getBatteryStatus() {
        List<PowerSource> batteries =
                systemInfo.getHardware().getPowerSources();

        if (batteries.isEmpty()) {
            return "Battery information unavailable";
        }

        PowerSource battery = batteries.get(0);

        return String.format(
                "%.0f%% | %s",
                battery.getRemainingCapacityPercent() * 100,
                battery.isCharging() ? "Charging" : "Not charging"
        );
    }

    public List<ProcessInfo> getTopProcesses() {
        List<OSProcess> currentProcesses =
                operatingSystem.getProcesses();

        List<ProcessInfo> result = new ArrayList<>();
        Map<Integer, OSProcess> updatedProcesses = new HashMap<>();

        for (OSProcess process : currentProcesses) {
            int pid = process.getProcessID();
            OSProcess previous = previousProcesses.get(pid);
            double cpu = 0;

            if (previous != null) {
                cpu = process.getProcessCpuLoadBetweenTicks(previous) * 100;
            }

            cpu = Math.max(0, cpu);

            result.add(new ProcessInfo(process.getName(), pid, cpu));
            updatedProcesses.put(pid, process);
        }

        previousProcesses.clear();
        previousProcesses.putAll(updatedProcesses);

        result.sort(Comparator.comparingDouble(
                ProcessInfo::getCpuUsage).reversed());

        return result.stream().limit(10).toList();
    }
}
