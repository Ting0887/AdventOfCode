import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.ArrayDeque;

public class day5_part2 {
    public static void main(String[] args) throws Exception {
        String filePath = "D:\\AdventOfCode\\2026\\testInput\\input_5.txt";
        List<String> buttons = parseInput(filePath);
        Queue<Long> q = new ArrayDeque<>();
        q.add(0L);
        HashSet<Long> h = new HashSet<>();
        h.add(0L);
        while (!q.isEmpty()) {
            long curr = q.poll();
            for (String btn : buttons) {
                long next = pressBtn(curr, btn);
                if (next > 9999) {
                    continue; 
                } 
                /*else if (!h.contains(next)) {
                    h.add(next);
                    q.add(next);
                }
                */
                else if (h.add(next)) {
                    q.offer(next);
                }
                
            }
       }
       long ans = 0;
       for (long num : h) {
            ans += num;
       }
       System.out.println("Ans : " + ans);
    }

    private static long pressBtn(long num, String btn) {
        // [A]
        // [*A]
        // [/A]
        // [oct]
        // [A -> B]
        // [bksp]
        if (btn.contains("bksp")) {
            return removeLastNum(num, btn);
        } else if (btn.contains("*")) {
            return multiNum(num, btn);
        } else if (btn.contains("oct")) {
            return toOctal(num, btn);
        } else if (btn.contains("/")) {
            return divideNum(num, btn);
        } else if (btn.contains("->")) {
            return replaceNum(num, btn);
        } else {
            return appendNum(num, btn);
        }
    }

    // [A]
    private static long appendNum(long num, String btn) {
        long n2 = extractNum(btn);

        if (num == 0) {
            return n2;
        }

        return Long.parseLong(String.valueOf(num) + n2);
    }

    // [oct]
    private static long toOctal(long num, String btn){
        String res = Long.toOctalString(num);
        return Long.valueOf(res);
    }

    // [A -> B]
    private static long replaceNum(long num, String btn) {
        String[] twoNums = btn.replace("[", "").replace("]", "").split("->");
        String replaceBefore = twoNums[0];
        String replaceAfter = twoNums[1];
        String numStr = String.valueOf(num);
        String new_numStr = numStr.replace(replaceBefore, replaceAfter);
        return Long.valueOf(new_numStr);
    }

    // [bksp]
    private static long removeLastNum(long num, String btn) {
        if (num < 10) {
            return 0;
        }
        return num / 10;
    }

    // [/A]
    private static long divideNum(long num, String btn) {
        long n2 = extractNum(btn);
        return (num / n2);
    }

    // [*A]
    private static long multiNum(long num, String btn) {
        long n2 = extractNum(btn);
        return num * n2;
    }

    private static long extractNum(String btn) {
        Pattern pattern = Pattern.compile("[+-]?\\d+");
        Matcher matcher = pattern.matcher(btn);
        long res = 0;
        while (matcher.find()){
            String num_str = matcher.group(0);
            res = Long.valueOf(num_str);
        }
        return res;
    }

    private static List<String> parseInput(String path) throws Exception {
        List<String> all_btn = new ArrayList<>();
        File file = new File(path);
        if (file.exists()) {
            try (Scanner sc = new Scanner(file)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    String[] btns = line.trim().split("\\s+");;
                    for (String btn : btns) {
                        all_btn.add(btn);
                    }
                }
            }
        } else {
            System.out.println("Input file not found: " + path);
        }
        return all_btn;
    }
}
