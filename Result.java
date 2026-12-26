import java.util.*;

public class Result {

    public static class Interval {
        public int start, end;
        public String pid; // null 表示 IDLE

        public Interval(int start, int end, String pid) {
            this.start = start;
            this.end = end;
            this.pid = pid;
        }
    }

    public String algo;
    public Integer quantum;
    public List<Process> processes;
    public List<String> timeline;
    public List<Interval> intervals;
    public double avgTurnaround;
    public double avgWeighted;
    public double avgWait;
    public int totalDuration;
    public int busyTime;
    public int idleTime;
    public double cpuUtil;
    public int switches;

    private String displayTitle() {
        switch (algo) {
            case "FCFS":         return "[FCFS] 先来先服务";
            case "SJF":          return "[SJF] 短作业优先";
            case "SRTN":         return "[SRTN] 最短剩余时间优先";
            case "RR":           return "[RR] 时间片轮转" + (quantum != null ? " (q=" + quantum + ")" : "");
            case "PRIORITY_NON": return "[PRIO-NP] 优先级调度（非抢占）";
            case "PRIORITY_PRE": return "[PRIO-P] 优先级调度（抢占）";
            default:             return algo;
        }
    }

    private static String center(String s, int width) {
        if (s.length() > width) s = s.substring(0, width);
        int pad = width - s.length();
        int left = pad / 2;
        int right = pad - left;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < left; i++) sb.append(' ');
        sb.append(s);
        for (int i = 0; i < right; i++) sb.append(' ');
        return sb.toString();
    }

    public void print() {
        System.out.println("==========================================================================");
        System.out.println(displayTitle());
        System.out.println("==========================================================================");

        // 1. 甘特图
        System.out.println("CPU 甘特图（IDLE 表示 CPU 空闲）");
        if (intervals.isEmpty()) {
            System.out.println("(无数据)");
        } else {
            final int W = 8;
            StringBuilder top = new StringBuilder("+");
            StringBuilder mid = new StringBuilder("|");
            StringBuilder timeLine = new StringBuilder();

            for (Interval iv : intervals) {
                top.append("--------+");
                String label = (iv.pid == null) ? "IDLE" : iv.pid;
                mid.append(center(label, W)).append("|");
                timeLine.append(String.format("%-9s", String.valueOf(iv.start)));
            }
            timeLine.append(intervals.get(intervals.size() - 1).end);

            System.out.println(top);
            System.out.println(mid);
            System.out.println(top);
            System.out.println(timeLine);

            // 时序行
            StringBuilder seq = new StringBuilder("时序: ");
            for (int i = 0; i < intervals.size(); i++) {
                if (i > 0) seq.append(" -> ");
                Interval iv = intervals.get(i);
                seq.append(iv.pid == null ? "IDLE" : iv.pid)
                        .append("(").append(iv.start).append("-").append(iv.end).append(")");
            }
            System.out.println(seq);
        }

        // 2. 逐进程指标
        System.out.println();
        System.out.println("逐进程指标");
        System.out.printf("%-6s%-8s%-7s%-6s%-7s%-8s%-6s%-10s%-6s%n",
                "PID", "Arrive", "Burst", "Prio", "Start", "Finish",
                "Turn", "Weighted", "Wait");
        for (Process p : processes) {
            System.out.printf("%-6s%-8d%-7d%-6d%-7d%-8d%-6d%-10.2f%-6d%n",
                    p.pid, p.arrival, p.burst, p.priority,
                    p.start, p.finish, p.turnaround, p.weighted, p.wait);
        }

        // 3. 汇总指标
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("平均周转时间: %.2f    平均带权周转时间: %.2f    平均等待时间: %.2f%n",
                avgTurnaround, avgWeighted, avgWait);
        System.out.printf("调度总时长: %d     忙碌时间: %d     空闲时间: %d     CPU 利用率: %.2f%%%n",
                totalDuration, busyTime, idleTime, cpuUtil * 100);
    }
}