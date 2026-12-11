import java.io.File;
import java.util.Scanner;

public class day4_part2 {
    public static void main(String[] args) throws Exception {
        String filePath = "D:\\AdventOfCode\\2026\\testInput\\input_4.txt";
        /*
        r o y g b v
        */
        String test_str = parseInput(filePath);
        int ans = 0;
        int s_len = test_str.length();
        for (int period = 1; period <= s_len; period++) {
            if (checkStr(test_str, period)) {
                ans += period;
                break;
            }
        }
        System.out.println("Ans: " + ans);
    }

    private static boolean checkStr(String s, int period) {

        // 記錄每個週期位置的顏色
        char[] pattern = new char[period];

        for (int idx = 0; idx < s.length(); idx++) {

            char current = s.charAt(idx);

            // 未知顏色不需要檢查
            if (current == '?') {
                continue;
            }

            // 找出所屬的週期位置
            int group = idx % period;

            // 第一次遇到已知顏色
            if (pattern[group] == '\0') {
                pattern[group] = current;
            }

            // 已經有顏色，但顏色不一致
            else if (pattern[group] != current) {
                return false;
            }
        }

        return true;
    }

    private static String parseInput(String path) throws Exception {
        StringBuilder sb = new StringBuilder();
        File file = new File(path);
        if (file.exists()) {
            try (Scanner sc = new Scanner(file)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    sb.append(line);
                }
            }
        } else {
            System.out.println("Input file not found: " + path);
        }
        return sb.toString();
    }
}
