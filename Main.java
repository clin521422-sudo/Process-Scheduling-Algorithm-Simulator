import java.util.*;

public class Main {

    private static List<Process> processes = new ArrayList<>();
    private static String caseName = "未命名";

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("        进程调度模拟器（交互式）");
        System.out.println("=========================================");

        inputProcesses();

        while (true) {
            printMenu();
            int choice = InputUtil.readInt("请选择操作: ", 0, 9);
            System.out.println();

            if (processes.isEmpty() && choice != 0 && choice != 1) {
                System.out.println("[提示] 还没有进程数据，请先选择 1 输入数据。\n");
                continue;
            }

            switch (choice) {
                case 0:
                    System.out.println("已退出，再见！");
                    return;
                case 1:
                    inputProcesses();
                    break;
                case 2:
                    FCFS.run(processes).print();
                    break;
                case 3:
                    SJF.run(processes).print();
                    break;
                case 4:
                    SRTN.run(processes).print();
                    break;
                case 5:
                    int q = InputUtil.readInt("请输入时间片长度（正整数）: ", 1, 1000);
                    RR.run(processes, q).print();
                    break;
                case 6:
                    PriorityNonPreemptive.run(processes).print();
                    break;
                case 7:
                    PriorityPreemptive.run(processes).print();
                    break;
                case 8:
                    runAll();
                    break;
                case 9:
                    rrAnalysis();
                    break;
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("-----------------------------------------");
        System.out.println("当前用例: " + caseName + "  进程数: " + processes.size());
        System.out.println("-----------------------------------------");
        System.out.println(" 1. 输入 / 重新输入进程数据");
        System.out.println(" 2. 运行 FCFS（先来先服务）");
        System.out.println(" 3. 运行 SJF（短作业优先）");
        System.out.println(" 4. 运行 SRTN（最短剩余时间优先）");
        System.out.println(" 5. 运行 RR（时间片轮转）");
        System.out.println(" 6. 运行 优先级非抢占");
        System.out.println(" 7. 运行 优先级抢占");
        System.out.println(" 8. 依次运行全部六种算法");
        System.out.println(" 9. RR 时间片影响分析");
        System.out.println(" 0. 退出");
        System.out.println("-----------------------------------------");
    }

    private static void inputProcesses() {
        System.out.println();
        System.out.println("========== 录入进程数据 ==========");
        caseName = InputUtil.readLine("用例名称（回车默认\"自定义\"）: ", "自定义");
        int n = InputUtil.readInt("请输入进程数量 n（1~100）: ", 1, 100);

        List<Process> list = new ArrayList<>();
        System.out.println("进程名将自动生成为 P1, P2, ...，无需手动输入。");
        System.out.println("请依次输入每个进程的：到达时间、服务时间、优先级");
        System.out.println("提示：优先级数值越小优先级越高；到达时间 ≥ 0，服务时间 > 0");

        for (int i = 0; i < n; i++) {
            String pid = "P" + (i + 1);
            System.out.println("-- 第 " + (i + 1) + " 个进程 (" + pid + ") --");
            int arrival  = InputUtil.readInt("  到达时间（≥0）: ", 0, 100000);
            int burst    = InputUtil.readInt("  服务时间（>0）: ", 1, 100000);
            int priority = InputUtil.readInt("  优先级（整数，越小越高）: ");
            list.add(new Process(pid, arrival, burst, priority, i));
        }

        processes = list;

        System.out.println("\n录入完成，进程列表如下：");
        System.out.printf("  %-8s %-8s %-8s %-8s%n", "进程", "到达", "服务", "优先级");
        for (Process p : processes) {
            System.out.printf("  %-8s %-8d %-8d %-8d%n",
                    p.pid, p.arrival, p.burst, p.priority);
        }
        System.out.println();
    }

    private static void runAll() {
        System.out.println("========== " + caseName + "：全部六种算法 ==========");
        int q = 2;

        FCFS.run(processes).print();
        System.out.println();
        SJF.run(processes).print();
        System.out.println();
        SRTN.run(processes).print();
        System.out.println();
        RR.run(processes, q).print();
        System.out.println();
        PriorityNonPreemptive.run(processes).print();
        System.out.println();
        PriorityPreemptive.run(processes).print();
    }

    private static void rrAnalysis() {
        System.out.println("========== RR 时间片影响分析 ==========");
        int qMin = InputUtil.readInt("起始时间片（≥1）: ", 1, 1000);
        int qMax = InputUtil.readInt("结束时间片（≥起始）: ", qMin, 1000);
        if (qMax - qMin > 50) {
            System.out.println("[提示] 范围较大，请稍候...");
        }

        System.out.println();
        System.out.printf("%-8s %-10s %-12s %-12s %-12s%n",
                "时间片", "切换次数", "平均周转", "平均带权", "CPU利用率");
        System.out.println("---------------------------------------------------------------");
        for (int q = qMin; q <= qMax; q++) {
            Result r = RR.run(processes, q);
            System.out.printf("%-8d %-10d %-12.2f %-12.2f %-11.2f%%%n",
                    q, r.switches, r.avgTurnaround, r.avgWeighted, r.cpuUtil * 100);
        }
        System.out.println("---------------------------------------------------------------");
    }
}