import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class day3_part1 {
    public static void main(String[] args) throws Exception {
        // input text file
        // D:\AdventOfCode\2026\testInput\input_3.txt
        String inputFilePath = "D:\\AdventOfCode\\2026\\testInput\\input_3.txt";
        List<String> grid = parseInputFile(inputFilePath);

        // count most squares
        // 從邊長 2 開始，逐步增加邊長，直到找不到符合條件的正方形
        // 固定左上角，檢查每個可能的正方形是否符合條件
        // 如果找到符合條件的正方形，+1，直到該邊長的所有正方形都檢查完畢，然後再增加邊長
        // (0, 0) (0, 1) (1, 0) (1, 1) 是一個邊長為 2 的正方形
        // (0, 1) (0, 2) (1, 1) (1, 2) 是一個邊長為 2 的正方形
        // ...
        // (0, 0) (0, 2) (2, 0) (2, 2)
        int count = 0;
        int maxSize = Math.min(grid.size(), grid.get(0).length());
        for (int size = 2; size <= maxSize; size++) {
            for (int row = 0; row <= grid.size() - size; row++) {
                for (int col = 0; col <= grid.get(0).length() - size; col++) {
                    // if not equal to #, return false
                    if (grid.get(row).charAt(col) != '#') {
                        continue;
                    }
                    if (isValidSquare(grid, row, col, size)) {
                        count++;
                    }
                }
            }
        }
        System.out.println("Count of squares: " + count);
    }

    // 存矩陣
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

    private static boolean isValidSquare(List<String> grid, int startRow, int startCol, int size) {
        // 左上角是否=#, false return
        if (!(grid.get(startRow).charAt(startCol) == '#')) {
            return false;
        }
        // 右上角是否=#
        if (!(grid.get(startRow).charAt(startCol + size - 1) == '#')) {
            return false;
        }
        // 左下角是否=#
        if (!(grid.get(startRow + size - 1).charAt(startCol) == '#')) {
            return false;
        }
        // 右下角是否=#
        if (!(grid.get(startRow + size - 1).charAt(startCol + size - 1) == '#')) {
            return false;
        }
        return true;
    }
}
