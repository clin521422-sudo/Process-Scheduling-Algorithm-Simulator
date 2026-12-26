import java.util.*;

public class FCFS {
    public static Result run(List<Process> procList) {
        List<Process> ps = SchedulerUtil.cloneAll(procList);
        // 按到达时间、输入顺序排序
        ps.sort(Comparator.comparingInt((Process p) -> p.arrival)
                .thenComparingInt(p -> p.index));

        List<String> timeline = new ArrayList<>();
        int t = 0;
        for (Process p : ps) {
            // 未到达先补 IDLE
            while (t < p.arrival) { timeline.add("IDLE"); t++; }
            if (p.start == -1) p.start = t;
            // 非抢占：一次执行完
            while (p.remaining > 0) {
                timeline.add(p.pid);
                p.remaining--;
                t++;
            }
            p.finish = t;
        }
        return SchedulerUtil.finalizeResult("FCFS", null, ps, timeline);
    }
}