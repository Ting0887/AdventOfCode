import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class day8_part2 {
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
                pwdStart = Long.valueOf(part);
            } else {
                pwdLength = Integer.valueOf(part);
            }
        }
        long actualPwdStart = 100000000000000L + pwdStart;
        StringBuilder password = new StringBuilder();
        for (long i = 0; i < pwdLength; i++) {
            password.append(charAt(seed, actualPwdStart + i));
        }
        System.out.println(password);
    }

    private static char charAt(String seed, long target) {
        long index = target;
        while (index > seed.length()) {
            long stage = findStage(index, seed.length());
            long previousLength = stage * (stage - 1) / 2 + seed.length();
            long relativeIndex = index - previousLength - 1;
            index = 2 * stage - 1 - relativeIndex;
        }
        return seed.charAt((int) index - 1);
    }

    private static long findStage(long target, int seedLength) {
        long low = 0;
        long high = target;
        while (low < high) {
            long mid = low + (high - low) / 2;
            long length;
            try {
                length = Math.multiplyExact(mid, mid + 1) / 2 + seedLength;
            } catch (ArithmeticException e) {
                length = Long.MAX_VALUE;
            }
            if (length >= target) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }
        return low;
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
