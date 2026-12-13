import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class day8_part1 {
    public static void main(String[] args) throws Exception {
        String filePath = "D:/AdventOfCode/2026/testInput/input_8.txt";
        List<String> data = parseInput(filePath);
        String seed = "";
        long pwdStart = 0;
        int pwdLength = 0;
        for (String s : data) {
            String part = s.split(":")[1].strip();
            if (s.contains("Seed")) {
                seed = part;
            } else if (s.contains("Password start")) {
                pwdStart = Integer.valueOf(part);
            } else {
                pwdLength = Integer.valueOf(part);
            }
        }
        // 0 12 234 3456 45678
        // 0 1
        // 1 2
        // 2 5
        // 3 9
        int idx = 0;
        int sub_tot = 1;
        StringBuilder newSeed = new StringBuilder(seed);
        while (newSeed.length() < pwdStart + pwdLength) {
            // reverse sub string
            String subStr = newSeed.substring(idx, idx + sub_tot);
            String reverseStr = reverseStr(subStr);
            newSeed.append(reverseStr);
            sub_tot += 1;
            idx += 1;
        }
        System.out.println("after seed start from " + pwdStart + " total length " + pwdLength + " " + newSeed.substring(pwdStart - 1, pwdStart + pwdLength - 1));
    }

    private static String reverseStr(String s) {
        return new StringBuilder(s).reverse().toString();
    }

    private static List<String> parseInput(String filePath) throws Exception {
        List<String> data = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("Input file not found: " + filePath);
        }
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                data.add(sc.nextLine());
            }
        }
        return data;
    }
}
