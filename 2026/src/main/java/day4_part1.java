
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Queue;
import java.util.LinkedList;
import java.util.HashMap;

public class day4_part1 {
    public static void main(String[] args) throws Exception {
        // input text file
        // D:\AdventOfCode\2026\testInput\input_4.txt
        // find shortest path from @ to S
        // 1. find @, S position, @ and S are not only one, but @ -> S is only one
        // avoid #, and find shortest path from @ to S
        // 2. BFS, use queue to store position, and use visited to avoid loop
        // return multiply all shortest distance from @ to S

        String inputFilePath = "D:\\AdventOfCode\\2026\\testInput\\input_4.txt";
        /*
        example:
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################
        */

        

    }
    // read

    private static int bfs(List<String> grid, int startRow, int startCol, int endRow, int endCol) {
        int rows = grid.size();
        int cols = grid.get(0).length();
        boolean[][] visited = new boolean[rows][cols];
        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{startRow, startCol, 0});
        visited[startRow][startCol] = true;

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int row = current[0];
            int col = current[1];
            int distance = current[2];

            if (row == endRow && col == endCol) {
                return distance;
            }

            for (int[] dir : directions) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];

                if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols &&
                    !visited[newRow][newCol] && grid.get(newRow).charAt(newCol) != '#') {
                    visited[newRow][newCol] = true;
                    queue.add(new int[]{newRow, newCol, distance + 1});
                }
            }
        }
        return -1;
    }
}
