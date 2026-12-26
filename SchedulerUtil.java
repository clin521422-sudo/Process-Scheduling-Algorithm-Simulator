import java.util.*;

public class SchedulerUtil {

    public static List<Process> cloneAll(List<Process> ps) {
        List<Process> list = new ArrayList<>(ps.size());
        for (Process p : ps) list.add(p.copy());
        return list;
    }

    public static Result finalizeResult(String algo, Integer quantum,
                                        List<Process> ps, List<String> timeline) {
        Result r = new Result();
        r.algo = algo;
        r.quantum = quantum;
        r.processes = ps;
        r.timeline = timeline;

        int n = ps.size();
        int totalBurst = 0;
        int firstArrival = Integer.MAX_VALUE;
        int endTime = 0;
        double sumT = 0, sumW = 0, sumWait = 0;

        for (Process p : ps) {
            p.turnaround = p.finish - p.arrival;
            p.wait = p.turnaround - p.burst;
            p.weighted = (double) p.turnaround / p.burst;

            sumT += p.turnaround;
            sumW += p.weighted;
            sumWait += p.wait;
            totalBurst += p.burst;

            if (p.arrival < firstArrival) firstArrival = p.arrival;
            if (p.finish > endTime) endTime = p.finish;
        }

        r.avgTurnaround = sumT / n;
        r.avgWeighted = sumW / n;
        r.avgWait = sumWait / n;

        r.totalDuration = endTime - firstArrival;
        r.busyTime = totalBurst;
        r.idleTime = r.totalDuration - r.busyTime;
        r.cpuUtil = (r.totalDuration > 0) ? (double) r.busyTime / r.totalDuration : 1.0;

        // 合并 timeline 为连续区间
        r.intervals = new ArrayList<>();
        int sz = timeline.size();
        if (sz > 0) {
            int s = 0;
            String cur = timeline.get(0);
            for (int i = 1; i <= sz; i++) {
                String x = (i < sz) ? timeline.get(i) : null;
                if (!Objects.equals(x, cur)) {
                    String pid = "IDLE".equals(cur) ? null : cur;
                    r.intervals.add(new Result.Interval(s, i, pid));
                    s = i;
                    cur = x;
                }
            }
        }

        // 切换次数：相邻非空闲区间 pid 不同则 +1
        int sw = 0;
        String lastPid = null;
        for (Result.Interval iv : r.intervals) {
            if (iv.pid == null) continue;
            if (lastPid != null && !lastPid.equals(iv.pid)) sw++;
            lastPid = iv.pid;
        }
        r.switches = sw;

        return r;
    }
}