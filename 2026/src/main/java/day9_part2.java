import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class day9_part2 {
    // 0:上(U), 1:下(D), 2:左(L), 3:右(R)
    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};
    private static final int[] OPP = {1, 0, 3, 2};

    private static int rows, cols, totalTraceCells;
    private static char[][] grid;
    // state[r][c][dir]: -1=未知, 0=斷開, 1=連接
    private static int[][][] state;

    // Union-Find 支援回溯（Rollback DSU）
    private static int[] parent;
    private static int[] compSize;
    private static int[] openEnds; // 該連通分量目前還有幾個「確定連出但尚未接上」或「潛在出口」的狀態

    // 操作歷史紀錄，用於 O(1) 回溯還原
    private static final List<int[]> stateHistory = new ArrayList<>(); // {r, c, dir, oldVal}
    private static final List<int[]> dsuHistory = new ArrayList<>();   // {rootB, rootA, oldSizeA}

    public static void main(String[] args) throws Exception {
        String filePath = "D:/AdventOfCode/2026/testInput/input_9.txt";
        List<String> dataInput = parseInput(filePath);

        rows = dataInput.size();
        cols = dataInput.get(0).length();
        grid = new char[rows][cols];
        state = new int[rows][cols][4];

        int nCells = rows * cols;
        parent = new int[nCells];
        compSize = new int[nCells];
        for (int i = 0; i < nCells; i++) {
            parent[i] = i;
            compSize[i] = 1;
        }

        totalTraceCells = 0;
        for (int r = 0; r < rows; r++) {
            String row = dataInput.get(r);
            for (int c = 0; c < cols; c++) {
                char ch = row.charAt(c);
                grid[r][c] = ch;
                state[r][c] = new int[]{-1, -1, -1, -1};
                if (ch != '#') totalTraceCells++;
            }
        }

        // 初始化邊界與已知連線
        if (!initBoard() || !solve()) {
            System.out.println("無解");
            return;
        }

        // 將最終 state 還原回 grid
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == '.') {
                    grid[r][c] = stateToChar(state[r][c]);
                }
            }
        }

        long totalTimes = calculateTime(grid, rows, cols);
        System.out.println("totalTimes = " + totalTimes);
    }

    private static boolean initBoard() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == '#') continue;
                int[] knownEdges = charToState(grid[r][c]);
                for (int d = 0; d < 4; d++) {
                    int nr = r + DR[d], nc = c + DC[d];
                    if (nr < 0 || nr >= rows || nc < 0 || nc >= cols || grid[nr][nc] == '#') {
                        if (knownEdges[d] == 1) return false;
                        if (!setEdge(r, c, d, 0)) return false;
                    } else if (knownEdges[d] != -1) {
                        if (!setEdge(r, c, d, knownEdges[d])) return false;
                    }
                }
            }
        }
        return true;
    }

    // 設定 (r, c) 往 d 方向的狀態為 val (0 或 1)，並同步對面鄰居與 DSU
    private static boolean setEdge(int r, int c, int d, int val) {
        int cur = state[r][c][d];
        int nr = r + DR[d], nc = c + DC[d];
        int opp = OPP[d];

        if (cur != -1 && cur != val) return false;
        if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] != '#'
                && state[nr][nc][opp] != -1 && state[nr][nc][opp] != val) {
            return false;
        }
        if (cur != -1) return true;

        if (val == 1) {
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols || grid[nr][nc] == '#') return false;
            int id1 = r * cols + c;
            int id2 = nr * cols + nc;
            int root1 = find(id1);
            int root2 = find(id2);

            // 若兩格已屬於同一連通分量，連接它們就會形成閉合迴圈！
            if (root1 == root2) {
                // 只有當該分量已經包含全圖所有非 '#' 格子時才允許閉合
                if (compSize[root1] != totalTraceCells) {
                    return false;
                }
            } else {
                union(root1, root2);
            }
        }

        if (cur == -1) recordAndSet(r, c, d, val);
        if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] != '#') {
            if (state[nr][nc][opp] == -1) {
                recordAndSet(nr, nc, opp, val);
            }
        }
        return true;
    }

    private static int[] charToState(char ch) {
        return switch (ch) {
            case '|' -> new int[]{1, 1, 0, 0};
            case '-' -> new int[]{0, 0, 1, 1};
            case 'F' -> new int[]{0, 1, 0, 1};
            case '7' -> new int[]{0, 1, 1, 0};
            case 'L' -> new int[]{1, 0, 0, 1};
            case 'J' -> new int[]{1, 0, 1, 0};
            case '.' -> new int[]{-1, -1, -1, -1};
            default -> throw new IllegalArgumentException("Unexpected grid cell: " + ch);
        };
    }

    private static void recordAndSet(int r, int c, int d, int val) {
        stateHistory.add(new int[]{r, c, d, state[r][c][d]});
        state[r][c][d] = val;
    }

    private static boolean propagate() {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (grid[r][c] == '#') continue;

                    int ones = 0, zeros = 0;
                    for (int d = 0; d < 4; d++) {
                        int v = state[r][c][d];
                        if (v == 1) ones++;
                        else if (v == 0) zeros++;
                    }

                    if (ones > 2 || zeros > 2) return false;

                    // 1. 度數限制推導
                    if (ones == 2 && zeros < 2) {
                        for (int d = 0; d < 4; d++) {
                            if (state[r][c][d] == -1) {
                                if (!setEdge(r, c, d, 0)) return false;
                                changed = true;
                            }
                        }
                    } else if (zeros == 2 && ones < 2) {
                        for (int d = 0; d < 4; d++) {
                            if (state[r][c][d] == -1) {
                                if (!setEdge(r, c, d, 1)) return false;
                                changed = true;
                            }
                        }
                    }

                    // 2. 提前閉合小迴圈剪枝：檢查未確定的鄰居是否屬於同一個連通分量
                    int myRoot = find(r * cols + c);
                    if (compSize[myRoot] < totalTraceCells) {
                        for (int d = 0; d < 4; d++) {
                            if (state[r][c][d] == -1) {
                                int nr = r + DR[d], nc = c + DC[d];
                                if (find(nr * cols + nc) == myRoot) {
                                    // 連過去會提前形成小圈 -> 強制斷開 (0)
                                    if (!setEdge(r, c, d, 0)) return false;
                                    changed = true;
                                }
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    private static boolean solve() {
        if (!propagate()) return false;

        // 找第一個還有未知邊(-1)的格子（優先找只剩2種可能的格子）
        int targetR = -1, targetC = -1, targetDir = -1;
        outer:
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == '#') continue;
                for (int d = 0; d < 4; d++) {
                    if (state[r][c][d] == -1) {
                        targetR = r;
                        targetC = c;
                        targetDir = d;
                        break outer;
                    }
                }
            }
        }

        // 所有邊都已確定 -> 驗證是否為單一大連通分量
        if (targetR == -1) {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (grid[r][c] != '#') {
                        return compSize[find(r * cols + c)] == totalTraceCells;
                    }
                }
            }
            return true;
        }

        // 針對該未確定邊嘗試 1 (連接) 與 0 (斷開)
        int stateSnap = stateHistory.size();
        int dsuSnap = dsuHistory.size();

        if (setEdge(targetR, targetC, targetDir, 1) && solve()) {
            return true;
        }
        rollback(stateSnap, dsuSnap);

        if (setEdge(targetR, targetC, targetDir, 0) && solve()) {
            return true;
        }
        rollback(stateSnap, dsuSnap);

        return false;
    }

    private static void rollback(int stateSnap, int dsuSnap) {
        while (stateHistory.size() > stateSnap) {
            int[] rec = stateHistory.remove(stateHistory.size() - 1);
            state[rec[0]][rec[1]][rec[2]] = rec[3];
        }
        while (dsuHistory.size() > dsuSnap) {
            int[] rec = dsuHistory.remove(dsuHistory.size() - 1);
            parent[rec[0]] = rec[0];
            compSize[rec[1]] = rec[2];
        }
    }

    private static int find(int x) {
        while (parent[x] != x) x = parent[x];
        return x;
    }

    private static void union(int rootA, int rootB) {
        if (rootA == rootB) return;
        if (compSize[rootA] < compSize[rootB]) {
            int tmp = rootA;
            rootA = rootB;
            rootB = tmp;
        }
        dsuHistory.add(new int[]{rootB, rootA, compSize[rootA]});
        parent[rootB] = rootA;
        compSize[rootA] += compSize[rootB];
    }

    private static char stateToChar(int[] s) {
        if (s[0] == 1 && s[1] == 1) return '|';
        if (s[2] == 1 && s[3] == 1) return '-';
        if (s[1] == 1 && s[3] == 1) return 'F';
        if (s[1] == 1 && s[2] == 1) return '7';
        if (s[0] == 1 && s[3] == 1) return 'L';
        if (s[0] == 1 && s[2] == 1) return 'J';
        return '.';
    }

    private static long calculateTime(char[][] c, int m, int n) {
        long totalTimes = 0L;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                long times = 1L + i + j * 1000L;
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
                String line = sc.nextLine();
                if (!line.isEmpty()) data.add(line);
            }
        }
        return data;
    }
}