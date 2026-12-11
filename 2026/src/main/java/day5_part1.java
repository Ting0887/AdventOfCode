import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.*;

public class day5_part1 {
    public static void main(String[] args) throws Exception {
        String filePath = "D:\\AdventOfCode\\2026\\testInput\\input_5.txt";
        Set<Long> res = new HashSet<>();
        List<String> buttons = parseInput(filePath);
        System.out.println(buttons);
        res.add(0L);
        // first times
        for (String btn1 : buttons) {
            System.out.println(btn1);
            long v1 = pressBtn(0, btn1);
            res.add(v1);
            // second times
            for (String btn2 : buttons) {
                long v2 = pressBtn(v1, btn2);
                res.add(v2);
                // third times
                for (String btn3 : buttons) {
                    long v3 = pressBtn(v2, btn3);
                    res.add(v3);
                } 
            }
        }
        System.out.println(res);
        long ans = 0;
        for (long num : res) {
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
