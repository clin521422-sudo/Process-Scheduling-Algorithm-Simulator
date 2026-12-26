import java.util.Scanner;

public class InputUtil {
    private static final Scanner sc = new Scanner(System.in);

    /** 读一个整数，非法输入会重新提示 */
    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  [错误] 请输入整数！");
            }
        }
    }

    /** 读一个整数，并限制在 [min, max] 范围内 */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            int v = readInt(prompt);
            if (v >= min && v <= max) return v;
            System.out.println("  [错误] 请输入 " + min + " ~ " + max + " 之间的整数！");
        }
    }

    /** 读一行字符串（去首尾空格），可为空则用默认值 */
    public static String readLine(String prompt, String defaultValue) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        return line.isEmpty() ? defaultValue : line;
    }

    /** 读一行字符串，不允许为空 */
    public static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("  [错误] 不能为空！");
        }
    }

    /** 读 y/n 确认 */
    public static boolean confirm(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String line = sc.nextLine().trim().toLowerCase();
            if (line.equals("y") || line.equals("yes")) return true;
            if (line.equals("n") || line.equals("no"))  return false;
            System.out.println("  [错误] 请输入 y 或 n！");
        }
    }
}