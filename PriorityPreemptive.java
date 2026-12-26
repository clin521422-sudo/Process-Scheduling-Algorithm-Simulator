import java.util.*;

public class PriorityPreemptive {
    public static Result run(List<Process> procList) {
        List<Process> ps = SchedulerUtil.cloneAll(procList);
        List<String> timeline = new ArrayList<>();
        int t = 0, done = 0, n = ps.size();

        while (done < n) {
            Process best = null;
            for (Process p : ps) {
                if (p.remaining > 0 && p.arrival <= t) {
                    if (best == null
                            || p.priority < best.priority
                            || (p.priority == best.priority && p.arrival < best.arrival)
                            || (p.priority == best.priority && p.arrival == best.arrival
                            && p.index < best.index)) {
                        best = p;
                    }
                }
            }
            if (best == null) { timeline.add("IDLE"); t++; continue; }

            if (best.start == -1) best.start = t;
            timeline.add(best.pid);   // 每拍重选 => 抢占式
            best.remaining--;
            t++;
            if (best.remaining == 0) { best.finish = t; done++; }
        }
        return SchedulerUtil.finalizeResult("PRIORITY_PRE", null, ps, timeline);
    }
}