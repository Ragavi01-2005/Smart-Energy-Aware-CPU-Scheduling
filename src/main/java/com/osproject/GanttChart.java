
package com.osproject;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class GanttChart {

    private static class Segment {

        private final String processName;
        private final int startTime;
        private final int endTime;

        public Segment(
                String processName,
                int startTime,
                int endTime) {

            this.processName = processName;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }

    public void show(
            Stage owner,
            List<SchedulingProcess> processes,
            String algorithm,
            int quantum,
            double batteryLevel) {

        List<Segment> segments;

        switch (algorithm) {

            case "FCFS":
                segments = buildFCFS(processes);
                break;

            case "SJF":
                segments = buildSJF(processes);
                break;

            case "Round Robin":
                segments = buildRoundRobin(processes, quantum);
                break;

            case "Energy-Aware":
                segments = buildEnergyAware(
                        processes, batteryLevel);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unknown scheduling algorithm");
        }

        displayChart(owner, segments, algorithm);
    }

    private List<Segment> buildFCFS(
            List<SchedulingProcess> processes) {

        List<SchedulingProcess> sorted =
                new ArrayList<>(processes);

        sorted.sort(
                Comparator.comparingInt(
                        SchedulingProcess::getArrivalTime)
                        .thenComparingInt(
                                SchedulingProcess::getPid));

        List<Segment> result = new ArrayList<>();

        int currentTime = 0;

        for (SchedulingProcess process : sorted) {

            if (process.getBurstTime() <= 0) {
                throw new IllegalArgumentException(
                        "Burst time must be greater than zero");
            }

            if (currentTime < process.getArrivalTime()) {

                result.add(new Segment(
                        "IDLE",
                        currentTime,
                        process.getArrivalTime()));

                currentTime = process.getArrivalTime();
            }

            int start = currentTime;
            int end = start + process.getBurstTime();

            result.add(new Segment(
                    process.getName(), start, end));

            currentTime = end;
        }

        return result;
    }

    private List<Segment> buildSJF(
            List<SchedulingProcess> processes) {

        List<SchedulingProcess> pending =
                new ArrayList<>(processes);

        List<Segment> result = new ArrayList<>();

        int currentTime = 0;

        while (!pending.isEmpty()) {

            SchedulingProcess selected = null;

            for (SchedulingProcess process : pending) {

                if (process.getBurstTime() <= 0) {
                    throw new IllegalArgumentException(
                            "Burst time must be greater than zero");
                }

                if (process.getArrivalTime() <= currentTime) {

                    if (selected == null ||
                            process.getBurstTime() <
                                    selected.getBurstTime() ||
                            (process.getBurstTime() ==
                                    selected.getBurstTime() &&
                                    process.getArrivalTime() <
                                            selected.getArrivalTime()) ||
                            (process.getBurstTime() ==
                                    selected.getBurstTime() &&
                                    process.getArrivalTime() ==
                                            selected.getArrivalTime() &&
                                    process.getPid() <
                                            selected.getPid())) {

                        selected = process;
                    }
                }
            }

            if (selected == null) {

                int nextArrival = pending.stream()
                        .mapToInt(
                                SchedulingProcess::getArrivalTime)
                        .min()
                        .orElse(currentTime);

                result.add(new Segment(
                        "IDLE", currentTime, nextArrival));

                currentTime = nextArrival;
                continue;
            }

            int start = currentTime;
            int end = start + selected.getBurstTime();

            result.add(new Segment(
                    selected.getName(), start, end));

            currentTime = end;

            pending.remove(selected);
        }

        return result;
    }

    private List<Segment> buildRoundRobin(
            List<SchedulingProcess> processes,
            int quantum) {

        if (quantum <= 0) {
            throw new IllegalArgumentException(
                    "Time quantum must be greater than zero");
        }

        List<SchedulingProcess> sorted =
                new ArrayList<>(processes);

        sorted.sort(
                Comparator.comparingInt(
                        SchedulingProcess::getArrivalTime)
                        .thenComparingInt(
                                SchedulingProcess::getPid));

        int size = sorted.size();

        int[] remaining = new int[size];

        for (int i = 0; i < size; i++) {

            remaining[i] = sorted.get(i).getBurstTime();

            if (remaining[i] <= 0) {
                throw new IllegalArgumentException(
                        "Burst time must be greater than zero");
            }
        }

        List<Segment> result = new ArrayList<>();

        Queue<Integer> readyQueue = new LinkedList<>();

        int currentTime = 0;
        int nextProcess = 0;
        int completed = 0;

        while (completed < size) {

            while (nextProcess < size &&
                    sorted.get(nextProcess).getArrivalTime()
                            <= currentTime) {

                readyQueue.add(nextProcess);
                nextProcess++;
            }

            if (readyQueue.isEmpty()) {

                int nextArrival =
                        sorted.get(nextProcess).getArrivalTime();

                result.add(new Segment(
                        "IDLE", currentTime, nextArrival));

                currentTime = nextArrival;
                continue;
            }

            int index = readyQueue.poll();

            int executionTime = Math.min(
                    quantum, remaining[index]);

            int start = currentTime;

            currentTime += executionTime;

            remaining[index] -= executionTime;

            result.add(new Segment(
                    sorted.get(index).getName(),
                    start,
                    currentTime));

            while (nextProcess < size &&
                    sorted.get(nextProcess).getArrivalTime()
                            <= currentTime) {

                readyQueue.add(nextProcess);
                nextProcess++;
            }

            if (remaining[index] > 0) {

                readyQueue.add(index);

            } else {

                completed++;
            }
        }

        return result;
    }

    private List<Segment> buildEnergyAware(
            List<SchedulingProcess> processes,
            double batteryLevel) {

        if (batteryLevel < 0 || batteryLevel > 100) {
            throw new IllegalArgumentException(
                    "Battery must be between 0 and 100");
        }

        List<SchedulingProcess> sorted =
                new ArrayList<>(processes);

        if (batteryLevel <= 20) {

            sorted.sort(
                    Comparator
                            .comparingInt(this::getPriority)
                            .thenComparingInt(
                                    SchedulingProcess::getArrivalTime)
                            .thenComparingInt(
                                    SchedulingProcess::getPid));

        } else {

            sorted.sort(
                    Comparator.comparingInt(
                            SchedulingProcess::getArrivalTime)
                            .thenComparingInt(
                                    SchedulingProcess::getPid));
        }

        List<Segment> result = new ArrayList<>();

        int currentTime = 0;

        for (SchedulingProcess process : sorted) {

            if (process.getBurstTime() <= 0) {
                throw new IllegalArgumentException(
                        "Burst time must be greater than zero");
            }

            if (currentTime < process.getArrivalTime()) {

                result.add(new Segment(
                        "IDLE",
                        currentTime,
                        process.getArrivalTime()));

                currentTime = process.getArrivalTime();
            }

            int start = currentTime;
            int end = start + process.getBurstTime();

            result.add(new Segment(
                    process.getName(), start, end));

            currentTime = end;
        }

        return result;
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

    private void displayChart(
            Stage owner,
            List<Segment> segments,
            String algorithm) {

        Label title = new Label(
                "CPU Gantt Chart");

        title.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1e3a8a;");

        Label subtitle = new Label(
                "Execution Timeline: " + algorithm);

        subtitle.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-text-fill: #475569;");

        HBox timeline = new HBox(3);

        timeline.setAlignment(Pos.CENTER_LEFT);
        timeline.setPadding(new Insets(25));

        for (Segment segment : segments) {

            int duration =
                    segment.endTime - segment.startTime;

            VBox block = new VBox(10);

            block.setAlignment(Pos.CENTER);
            block.setPadding(new Insets(12, 5, 12, 5));

            Label processLabel =
                    new Label(segment.processName);

            processLabel.setStyle(
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 15px;" +
                    "-fx-font-weight: bold;");

            Label timeLabel = new Label(
                    segment.startTime + " - " +
                    segment.endTime);

            timeLabel.setStyle(
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;");

            block.getChildren().addAll(
                    processLabel, timeLabel);

            int width = Math.max(85, duration * 65);

            block.setMinWidth(width);
            block.setPrefWidth(width);
            block.setMinHeight(85);

            String color = getColor(segment.processName);

            block.setStyle(
                    "-fx-background-color: " + color + ";" +
                    "-fx-background-radius: 8;");

            timeline.getChildren().add(block);
        }

        ScrollPane scrollPane = new ScrollPane(timeline);

        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);
        scrollPane.setPrefHeight(150);

        Label explanation = new Label(
                "Each block represents the process using the CPU. " +
                "The numbers show its start and end times.");

        explanation.setWrapText(true);

        VBox layout = new VBox(
                20,
                title,
                subtitle,
                scrollPane,
                explanation);

        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.CENTER_LEFT);

        layout.setStyle(
                "-fx-background-color: #f1f5f9;");

        Stage stage = new Stage();

        if (owner != null) {
            stage.initOwner(owner);
        }

        stage.setTitle("CPU Scheduling Gantt Chart");

        stage.setScene(
                new Scene(layout, 850, 300));

        stage.show();
    }

    private String getColor(String processName) {

        switch (processName) {

            case "P1":
                return "#2563eb";

            case "P2":
                return "#0d9488";

            case "P3":
                return "#7c3aed";

            case "P4":
                return "#ea580c";

            default:
                return "#64748b";
        }
    }
}
