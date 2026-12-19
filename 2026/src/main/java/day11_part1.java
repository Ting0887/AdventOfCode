import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class day11_part1 {
    public static void main(String[] args) throws Exception {
        String filePath = "../../../testInput/input_11.txt";
        List<String> data = parseInput(filePath);
        long initAcc = 2026;
        String num = "";
        for (String d : data) {
            System.out.println(d);
            if (d.contains("if")) {
                    String[] part = d.split("if");
                    String operate = part[0].strip();
                    String condition = part[1].strip();
                    initAcc = doCondition(condition, operate, initAcc);
            } else {
                String[] part = d.split("=");
                String p1 = part[1];
                if (p1.contains("- acc")) {
                    num = p1.split("- acc")[0].strip();
                    initAcc = Long.valueOf(num) - initAcc;
                } else {
                    num = p1.split("\\+")[1].strip();
                    initAcc = Long.valueOf(num) + initAcc;   
                }
            }
        }
        System.out.println(initAcc);
    }

    private static long doCondition(String condition, String operate, long acc) {
        long num;
        String part = operate.split("=")[1].strip();

        boolean isSubtract = part.contains("- acc");

        if (isSubtract) {
            num = Long.parseLong(part.split("- acc")[0].strip());
        } else {
            num = Long.parseLong(part.split("\\+")[1].strip());
        }

        long conditionNum;
        boolean conditionMet;

        if (condition.contains("<")) {
            conditionNum = Long.parseLong(condition.split("<")[1].strip());
            conditionMet = acc < conditionNum;
        } else {
            conditionNum = Long.parseLong(condition.split(">")[1].strip());
            conditionMet = acc > conditionNum;
        }

        if (!conditionMet) {
            return acc;
        }

        if (isSubtract) {
            return num - acc;
        } else {
            return acc + num;
        }
    }

    private static List<String> parseInput(String filePath) throws Exception {
        List<String> data = new ArrayList<>();
        File file = new File(filePath);
        if (file.exists()) {
            try (Scanner sc = new Scanner(file.getAbsoluteFile())) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    if (!line.isEmpty()) data.add(line);
                }
            }
        } else {
             throw new IllegalArgumentException("Input file not found: " + filePath);
        }
        return data;
    }
}
