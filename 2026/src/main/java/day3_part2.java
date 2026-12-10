import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class day3_part2 {
    public static void main(String[] args) throws Exception {
        // input text file
        // D:\AdventOfCode\2026\testInput\input_3.txt
        String inputFilePath = "D:\\AdventOfCode\\2026\\testInput\\input_3.txt";
        List<String> grid = parseInputFile(inputFilePath);

        // 計算符合條件的正方形數量
        // 因為旋轉後的正方形需要計算，所以四邊長度要等長

        List<int[]> trees = getTreePositions(grid);
        int count = 0;
        for (int i = 0; i < trees.size(); i++) {
            for (int j = i + 1; j < trees.size(); j++) {
                int r1 = trees.get(i)[0];
                int c1 = trees.get(i)[1];
                int r2 = trees.get(j)[0];
                int c2 = trees.get(j)[1];

                int dr = r2 - r1;
                int dc = c2 - c1;

                int r3 = r1 + r2 - dc;
                int c3 = c1 + c2 + dr;

                int r4 = r1 + r2 + dc;
                int c4 = c1 + c2 - dr;

                if (r3 % 2 != 0 || c3 % 2 != 0 ||
                    r4 % 2 != 0 || c4 % 2 != 0) {
                    continue;
                }

                r3 /= 2;
                c3 /= 2;
                r4 /= 2;
                c4 /= 2;

                if (r3 >= 0 && r3 < grid.size() && c3 >= 0 && c3 < grid.get(0).length() &&
                    r4 >= 0 && r4 < grid.size() && c4 >= 0 && c4 < grid.get(0).length()) {
                    if (grid.get(r3).charAt(c3) == '#' && grid.get(r4).charAt(c4) == '#') {
                        count++;
                    }
                }
            }
        }
        System.out.println("Count of squares: " + count / 2); // 每個正方形會被計算兩次，所以除以 2

    }
    private static List<String> parseInputFile(String inputFilePath) throws Exception {
        List<String> grid = new ArrayList<>();
        Scanner scanner = new Scanner(new File(inputFilePath));
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            grid.add(line);
        }
        scanner.close();
        return grid;
    }

    // 取得所有樹的位置
    private static List<int[]> getTreePositions(List<String> grid) {
        List<int[]> trees = new ArrayList<>();

        for (int row = 0; row < grid.size(); row++) {
            for (int col = 0; col < grid.get(row).length(); col++) {
                if (grid.get(row).charAt(col) == '#') {
                    trees.add(new int[]{row, col});
                }
            }
        }

        return trees;
    }
}
