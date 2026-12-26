import java.util.*;

public class PriorityNonPreemptive {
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
            while (best.remaining > 0) {
                timeline.add(best.pid);
                best.remaining--;
                t++;
            }
            best.finish = t;
            done++;
        }
        return SchedulerUtil.finalizeResult("PRIORITY_NON", null, ps, timeline);
    }
}