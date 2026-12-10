import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

public class day2_part1 {
    public static void main(String[] args) throws Exception {
        // input text file
        // D:\AdventOfCode\2026\testInput\input_2.txt
        String inputFilePath = "D:\\AdventOfCode\\2026\\testInput\\input_2.txt";
        // r, o, y, g, b, v
        // curr, +1, +2, +3, +4, +5, +6(next curr)

        // distance = (targetIndex - currentIndex + 6) % 6;
        List<Character> colorsList = parseInputFile(inputFilePath);
        String colors = "rrbbyy";

        // 機器人初始位置
        int currentIndex = 0;

        long res = 0;

        for (char targetColor : colorsList) {

            // 找出目標顏色的 index
            int targetIndex = colors.indexOf(targetColor);

            // 計算移動距離
            int distance = (targetIndex - currentIndex + 6) % 6;

            // 如果目標顏色與目前顏色相同，代表要走完整一圈
            if (distance == 0) {
                distance = 6;
            }

            // 累加距離
            res += distance;

            // 更新機器人目前位置
            currentIndex = targetIndex;
        }

        System.out.println("Result: " + res);
    }
    private static List<Character> parseInputFile(String inputFilePath) throws Exception {
        List<Character> colorsList = new ArrayList<>();
        File file = new File(inputFilePath);
        if (file.exists()) {
            try (Scanner sc = new Scanner(file)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    for (char c : line.toCharArray()) {
                        colorsList.add(c);
                    }
                }
            }
        } else {
            System.out.println("Input file not found: " + inputFilePath);
        }
        return colorsList;
    }
}
