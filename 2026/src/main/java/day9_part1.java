import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class day9_part1 {
    public static void main(String[] args) throws Exception {
        String filePath = "D:/AdventOfCode/2026/testInput/input_9.txt";
        List<String> dataInput = parseInput(filePath);

        
        int m = dataInput.size();
        int n = dataInput.get(0).length();
        char[][] grid = new char[m][n];

        // 儲存成一個陣列
        for (int i = 0; i < m; i++) {
            String row = dataInput.get(i);
            for (int j = 0; j < row.length(); j++) {
                grid[i][j] = row.charAt(j);
            }
        }

        fillGrid(grid, m, n);
        
        // print grid
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                System.out.print(grid[i][j]);
            }
            System.out.println();
        }

        // calculate result
        long totalTimes = calculateTime(grid, m, n);
        System.out.println("totalTimes = " + totalTimes);
    }

    private static void fillGrid(char[][] grid, int rows, int cols) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (grid[r][c] != '.') continue;

                    // 0:上, 1:下, 2:左, 3:右
                    // 1 = 確定連通, 0 = 確定斷開, -1 = 未知
                    int[] dirStatus = new int[4];
                    dirStatus[0] = checkUp(grid, r, c, rows);
                    dirStatus[1] = checkDown(grid, r, c, rows);
                    dirStatus[2] = checkLeft(grid, r, c, cols);
                    dirStatus[3] = checkRight(grid, r, c, cols);

                    int conn = 0, block = 0;
                    for (int s : dirStatus) {
                        if (s == 1) conn++;
                        else if (s == 0) block++;
                    }

                    // 湊滿 2 個連通 -> 其餘未知都算斷開(0)
                    if (conn == 2) {
                        for (int i = 0; i < 4; i++) {
                            if (dirStatus[i] == -1) dirStatus[i] = 0;
                        }
                        grid[r][c] = dirsToChar(dirStatus);
                        changed = true;
                    }
                    // 湊滿 2 個斷開 -> 其餘未知都算連通(1)
                    else if (block == 2) {
                        for (int i = 0; i < 4; i++) {
                            if (dirStatus[i] == -1) dirStatus[i] = 1;
                        }
                        grid[r][c] = dirsToChar(dirStatus);
                        changed = true;
                    }
                }
            }
        }
    }

    private static int checkUp(char[][] grid, int r, int c, int rows) {
        if (r == 0) return 0;
        char nb = grid[r - 1][c];
        if (nb == '#') return 0;
        if (nb == '.') return -1;
        // 上方鄰居有往下連 ('|', 'F', '7') 才是連通
        return (nb == '|' || nb == 'F' || nb == '7') ? 1 : 0;
    }

    private static int checkDown(char[][] grid, int r, int c, int rows) {
        if (r == rows - 1) return 0;
        char nb = grid[r + 1][c];
        if (nb == '#') return 0;
        if (nb == '.') return -1;
        // 下方鄰居有往上連 ('|', 'L', 'J') 才是連通
        return (nb == '|' || nb == 'L' || nb == 'J') ? 1 : 0;
    }

    private static int checkLeft(char[][] grid, int r, int c, int cols) {
        if (c == 0) return 0;
        char nb = grid[r][c - 1];
        if (nb == '#') return 0;
        if (nb == '.') return -1;
        // 左方鄰居有往右連 ('-', 'F', 'L') 才是連通
        return (nb == '-' || nb == 'F' || nb == 'L') ? 1 : 0;
    }

    private static int checkRight(char[][] grid, int r, int c, int cols) {
        if (c == cols - 1) return 0;
        char nb = grid[r][c + 1];
        if (nb == '#') return 0;
        if (nb == '.') return -1;
        // 右方鄰居有往左連 ('-', '7', 'J') 才是連通
        return (nb == '-' || nb == '7' || nb == 'J') ? 1 : 0;
    }

    private static char dirsToChar(int[] d) {
        // d[0]=上, d[1]=下, d[2]=左, d[3]=右
        if (d[0] == 1 && d[1] == 1) return '|';
        if (d[2] == 1 && d[3] == 1) return '-';
        if (d[1] == 1 && d[3] == 1) return 'F';
        if (d[1] == 1 && d[2] == 1) return '7';
        if (d[0] == 1 && d[2] == 1) return 'J';
        if (d[0] == 1 && d[3] == 1) return 'L';
        return '.';
    }

    private static long calculateTime(char[][] c, int m, int n) {
        long totalTimes = 0L;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                long times = 1 + i + j * 1000L;
                if (c[i][j] == '#' || c[i][j] == '.') continue;
                else if (c[i][j] == 'F') times *= 5;
                else if (c[i][j] == '7') times *= 7;
                else if (c[i][j] == 'L') times *= 11;
                else if (c[i][j] == 'J') times *= 13;
                else if (c[i][j] == '-') times *= 3;
                else if (c[i][j] == '|') times *= 2;
                totalTimes += times;
            }
        }
        return totalTimes;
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
