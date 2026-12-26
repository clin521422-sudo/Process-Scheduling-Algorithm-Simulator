import java.util.*;

public class RR {
    public static Result run(List<Process> procList, int quantum) {
        List<Process> ps = SchedulerUtil.cloneAll(procList);
        List<String> timeline = new ArrayList<>();
        List<Process> sorted = new ArrayList<>(ps);
        sorted.sort(Comparator.comparingInt((Process p) -> p.arrival)
                .thenComparingInt(p -> p.index));

        Deque<Process> q = new ArrayDeque<>();
        int t = 0, done = 0, n = ps.size();
        int nextIdx = 0;
        Process current = null;
        int sliceLeft = 0;

        while (done < n) {
            // 当前时刻新到达 -> 队尾
            while (nextIdx < n && sorted.get(nextIdx).arrival <= t) {
                q.offer(sorted.get(nextIdx));
                nextIdx++;
            }

            if (current == null) {
                if (q.isEmpty()) { timeline.add("IDLE"); t++; continue; }
                current = q.poll();
                sliceLeft = quantum;
            }

            if (current.start == -1) current.start = t;
            timeline.add(current.pid);
            current.remaining--;
            t++;
            sliceLeft--;

            // t 时刻新到达先入队（保证时间片耗尽时排在 current 前面）
            while (nextIdx < n && sorted.get(nextIdx).arrival <= t) {
                q.offer(sorted.get(nextIdx));
                nextIdx++;
            }

            if (current.remaining == 0) {
                current.finish = t;
                done++;
                current = null;
            } else if (sliceLeft == 0) {
                q.offer(current);
                current = null;
            }
        }
        return SchedulerUtil.finalizeResult("RR", quantum, ps, timeline);
    }
}