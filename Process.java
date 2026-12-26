public class Process {
    public String pid;
    public int arrival;
    public int burst;
    public int priority;   // 数值越小优先级越高
    public int index;      // 输入顺序，用于稳定排序

    // 运行期状态
    public int remaining;
    public int start = -1;
    public int finish;
    public int turnaround;
    public int wait;
    public double weighted;

    public Process(String pid, int arrival, int burst, int priority, int index) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
        this.index = index;
        this.remaining = burst;
    }

    /** 深拷贝，保证每次调度互不影响 */
    public Process copy() {
        return new Process(pid, arrival, burst, priority, index);
    }
}