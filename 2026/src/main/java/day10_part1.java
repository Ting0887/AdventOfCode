
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

public class day10_part1 {
    private static final long UNREACHABLE = Long.MAX_VALUE / 4;

    public static void main(String[] args) throws IOException {
        String inputFilePath = args.length > 0
                ? args[0]
                : "D:\\AdventOfCode\\2026\\testInput\\input_10.txt";
        List<List<String>> mazes = readMazes(inputFilePath);
        BigInteger product = BigInteger.ONE;
        for (int i = 0; i < mazes.size(); i++) {
            product = product.multiply(BigInteger.valueOf(solveMaze(mazes.get(i), i + 1)));
        }

        System.out.println("Product of region totals: " + product);
    }

    private static List<List<String>> readMazes(String inputFilePath) throws IOException {
        List<List<String>> mazes = new ArrayList<>();
        List<String> currentMaze = new ArrayList<>();
        for (String line : Files.readAllLines(Path.of(inputFilePath))) {
            if (line.isBlank()) {
                if (!currentMaze.isEmpty()) {
                    mazes.add(new ArrayList<>(currentMaze));
                    currentMaze.clear();
                }
            } else {
                currentMaze.add(line);
            }
        }
        if (!currentMaze.isEmpty()) {
            mazes.add(currentMaze);
        }
        if (mazes.isEmpty()) {
            throw new IllegalArgumentException("The input contains no mazes.");
        }
        return mazes;
    }

    private static long solveMaze(List<String> grid, int mazeNumber) {
        if (grid.isEmpty()) {
            throw new IllegalArgumentException("The maze is empty.");
        }

        int cols = grid.get(0).length();
        List<int[]> starts = new ArrayList<>();
        List<int[]> ends = new ArrayList<>();
        for (int row = 0; row < grid.size(); row++) {
            if (grid.get(row).length() != cols) {
                throw new IllegalArgumentException("The maze must be rectangular.");
            }
            for (int col = 0; col < cols; col++) {
                char cell = grid.get(row).charAt(col);
                if (cell == '@') {
                    starts.add(new int[]{row, col});
                } else if (cell == 'S') {
                    ends.add(new int[]{row, col});
                }
            }
        }

        if (starts.isEmpty() || starts.size() != ends.size()) {
            throw new IllegalArgumentException(
                    "The maze must have the same non-zero number of @ and S cells.");
        }

        long[][] costs = new long[starts.size()][ends.size()];
        for (int robot = 0; robot < starts.size(); robot++) {
            int[][] distances = bfsDistances(grid, starts.get(robot));
            for (int shelter = 0; shelter < ends.size(); shelter++) {
                int[] end = ends.get(shelter);
                int distance = distances[end[0]][end[1]];
                costs[robot][shelter] = distance < 0 ? UNREACHABLE : distance;
            }
        }

        int[] assignment = minimumCostAssignment(costs);
        long mazeTotal = 0;
        for (int robot = 0; robot < assignment.length; robot++) {
            int shelter = assignment[robot];
            long distance = costs[robot][shelter];
            if (distance == UNREACHABLE) {
                throw new IllegalArgumentException(
                        "The maze has no complete reachable robot-to-shelter assignment.");
            }
            mazeTotal = Math.addExact(mazeTotal, distance);
            System.out.printf("Maze %d: @(%d,%d) -> S(%d,%d): %d%n",
                    mazeNumber,
                    starts.get(robot)[0], starts.get(robot)[1],
                    ends.get(shelter)[0], ends.get(shelter)[1],
                    distance);
        }

        System.out.printf("Maze %d total: %d%n", mazeNumber, mazeTotal);
        return mazeTotal;
    }

    private static int[][] bfsDistances(List<String> grid, int[] start) {
        int rows = grid.size();
        int cols = grid.get(0).length();
        int[][] distances = new int[rows][cols];
        for (int[] row : distances) {
            Arrays.fill(row, -1);
        }

        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(start);
        distances[start[0]][start[1]] = 0;

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int row = current[0];
            int col = current[1];

            for (int[] dir : directions) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];

                if (newRow >= 0 && newRow < rows && newCol >= 0 && newCol < cols &&
                    distances[newRow][newCol] < 0 && grid.get(newRow).charAt(newCol) != '#') {
                    distances[newRow][newCol] = distances[row][col] + 1;
                    queue.add(new int[]{newRow, newCol});
                }
            }
        }
        return distances;
    }

    private static int[] minimumCostAssignment(long[][] costs) {
        int size = costs.length;
        long[] robotPotential = new long[size + 1];
        long[] shelterPotential = new long[size + 1];
        int[] matchedRobot = new int[size + 1];
        int[] previousShelter = new int[size + 1];

        for (int robot = 1; robot <= size; robot++) {
            matchedRobot[0] = robot;
            long[] minReducedCost = new long[size + 1];
            Arrays.fill(minReducedCost, UNREACHABLE);
            boolean[] used = new boolean[size + 1];
            int currentShelter = 0;

            do {
                used[currentShelter] = true;
                int currentRobot = matchedRobot[currentShelter];
                long delta = UNREACHABLE;
                int nextShelter = 0;

                for (int shelter = 1; shelter <= size; shelter++) {
                    if (!used[shelter]) {
                        long reducedCost = costs[currentRobot - 1][shelter - 1]
                                - robotPotential[currentRobot] - shelterPotential[shelter];
                        if (reducedCost < minReducedCost[shelter]) {
                            minReducedCost[shelter] = reducedCost;
                            previousShelter[shelter] = currentShelter;
                        }
                        if (minReducedCost[shelter] < delta) {
                            delta = minReducedCost[shelter];
                            nextShelter = shelter;
                        }
                    }
                }

                if (delta == UNREACHABLE) {
                    throw new IllegalArgumentException(
                            "The maze has no complete reachable robot-to-shelter assignment.");
                }

                for (int shelter = 0; shelter <= size; shelter++) {
                    if (used[shelter]) {
                        robotPotential[matchedRobot[shelter]] += delta;
                        shelterPotential[shelter] -= delta;
                    } else if (minReducedCost[shelter] < UNREACHABLE) {
                        minReducedCost[shelter] -= delta;
                    }
                }
                currentShelter = nextShelter;
            } while (matchedRobot[currentShelter] != 0);

            do {
                int priorShelter = previousShelter[currentShelter];
                matchedRobot[currentShelter] = matchedRobot[priorShelter];
                currentShelter = priorShelter;
            } while (currentShelter != 0);
        }

        int[] assignment = new int[size];
        for (int shelter = 1; shelter <= size; shelter++) {
            assignment[matchedRobot[shelter] - 1] = shelter - 1;
        }
        return assignment;
    }
}
