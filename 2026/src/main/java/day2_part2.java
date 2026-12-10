import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;

public class day2_part2 {
    public static void main(String[] args) throws Exception {
        // input text file
        // D:\AdventOfCode\2026\testInput\input_2.txt
        String inputFilePath = "D:\\AdventOfCode\\2026\\testInput\\input_2.txt";
        // r, o, y, g, b, v
        // curr, +1, +2, +3, +4, +5, +6(next curr)

        // distance = (targetIndex - currentIndex + 6) % 6;
        List<Character> colorsList = parseInputFile(inputFilePath);
        List<Character> rearrangedColorsList = rearrangeColors(colorsList);

        String colors = "roygbv";

        // 機器人初始位置
        int currentIndex = 0;

        long res = 0;

        for (char targetColor : rearrangedColorsList) {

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

    // read the input file and return a list of characters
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
    // rearrange the colors, try to find maximum distance
    private static List<Character> rearrangeColors(List<Character> colorsList) {
        String colors = "roygbv";

        // 1. 統計每種顏色的數量
        Map<Character, Integer> colorCountMap = new HashMap<>();

        for (char c : colorsList) {
            if (colors.indexOf(c) == -1) {
                throw new IllegalArgumentException("Invalid color: " + c);
            }

            colorCountMap.put(
                c, colorCountMap.getOrDefault(c, 0) + 1
            );
        }

        // 2. 初始位置：r
        int currentIndex = 0;

        List<Character> rearrangedColors = new ArrayList<>();

        // 3. 每次選擇移動距離最大的顏色
        while (rearrangedColors.size() < colorsList.size()) {

            int maxDistance = -1;
            int bestIndex = -1;

            // 檢查六種顏色
            for (int i = 0; i < colors.length(); i++) {

                char targetColor = colors.charAt(i);

                // 確認該顏色還有剩餘指令
                if (colorCountMap.getOrDefault(targetColor, 0) <= 0) {
                    continue;
                }

                // 計算移動距離
                int distance = (i - currentIndex + 6) % 6;

                if (distance == 0) {
                    distance = 6;
                }

                // 找出最大距離
                if (distance > maxDistance) {
                    maxDistance = distance;
                    bestIndex = i;
                }
            }

            // 4. 選擇最佳顏色
            char selectedColor = colors.charAt(bestIndex);

            rearrangedColors.add(selectedColor);

            // 5. 剩餘數量減一
            colorCountMap.put(
                selectedColor,
                colorCountMap.get(selectedColor) - 1
            );

            // 6. 更新目前位置
            currentIndex = bestIndex;
        }

        return rearrangedColors;
    }
}
