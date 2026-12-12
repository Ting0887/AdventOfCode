import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;

public class day6_part2 {
    public static void main(String[] args) throws Exception {
        String filePath = "D:\\AdventOfCode\\2026\\testInput\\input_6.txt";
        List<String> inputData = parseInput(filePath);
        Map<Integer, Set<Integer>> graph = new HashMap<>();

        int n1 = 0;
        int n2 = 0;

        Set<Integer> totalNode = new HashSet<>();
        for (String nodes : inputData) {
            String node1 = nodes.split("-")[0];
            // check node1 is number
            if (isNumeric(node1)) {
                n1 = Integer.valueOf(node1);
                totalNode.add(n1);
            }
            Set<Integer> s = new HashSet<>();
            String node2 = nodes.split("-")[1];
            // check node2 has comma
            if (node2.contains(",")) {
                String[] otherNodes = node2.split(",");
                for (String node : otherNodes) {
                    if (isNumeric(node)) {
                        n2 = Integer.valueOf(node);
                        s.add(n2);
                        totalNode.add(n2);
                    }        
                }
            } else {
                n2 = Integer.valueOf(node2);
                s.add(n2);
                totalNode.add(n2);
            }
            // graph add elements
            for (Integer neighbor : s) {
                graph.computeIfAbsent(n1, k -> new HashSet<>()).add(neighbor);
                graph.computeIfAbsent(neighbor, k -> new HashSet<>()).add(n1);
            }
        }

        List<Integer> corners = new ArrayList<>();
        for (Integer node : graph.keySet()) {
            int degree = graph.get(node).size();
            if (degree == 2) {
                System.out.println("cornor node = " + node);
                corners.add(node);
            }
        }
        int cornerA = -1;
        int cornerB = -1;

        int sideLength = (int) Math.sqrt(totalNode.size());

        if (sideLength * sideLength != cntNode) {
            throw new IllegalStateException("節點數量不是正方形網格");
        }

        for (int i = 0; i < corners.size(); i++) {
            for (int j = i + 1; j < corners.size(); j++) {

                int a = corners.get(i);
                int b = corners.get(j);

                Map<Integer, Integer> distance = bfs(graph, a);

                if (distance.get(b) == sideLength - 1) {
                    cornerA = a;
                    cornerB = b;
                    break;
                }
            }

            if (cornerA != -1) {
                break;
            }
        }

        if (cornerA == -1) {
            throw new IllegalStateException("找不到相鄰角落");
        }
        // 
        Map<Integer, Integer> distA = bfs(graph, cornerA);
        Map<Integer, Integer> distB = bfs(graph, cornerB);

        // System.out.println(graph);
        // totalNode
        int cntNode = totalNode.size();
        System.out.println("total Node = " + cntNode);
        
        // sqrt side Length
        System.out.println("sqrt sideLength = " + sideLength);

        // 三個已知節點 ID
        int[] anchorIds = {1, 2, 3};

        // 題目提供的實際 X、Y 座標
        int[] actualXs = {47, 29, 56};
        int[] actualYs = {30, 59, 35};

        // 先計算第一個錨點的 Grid 座標
        int firstId = anchorIds[0];

        int firstGridX = (
            distA.get(firstId) - distB.get(firstId) + sideLength - 1
        ) / 2;

        int firstGridY = (
            distA.get(firstId) + distB.get(firstId) - (sideLength - 1)
        ) / 2;

        // 從第一個錨點推導常數
        int offsetX = actualXs[0] - firstGridX;
        int offsetY = actualYs[0] + firstGridY;

        // 驗證另外兩個錨點
        for (int i = 0; i < anchorIds.length; i++) {
            int id = anchorIds[i];

            int gridX = (
                distA.get(id) - distB.get(id) + sideLength - 1
            ) / 2;

            int gridY = (
                distA.get(id) + distB.get(id) - (sideLength - 1)
            ) / 2;

            if (actualXs[i] != gridX + offsetX ||
                actualYs[i] != offsetY - gridY) {

                throw new IllegalStateException(
                    "座標轉換驗證失敗，ID = " + id
                );
            }
        }

        System.out.println("offsetX = " + offsetX);
        System.out.println("offsetY = " + offsetY);

        for (int i = 0; i < corners.size(); i++) {
            for (int j = i + 1; j < corners.size(); j++) {

                int a = corners.get(i);
                int b = corners.get(j);

                Map<Integer, Integer> distance = bfs(graph, a);

                System.out.println(
                    a + " -> " + b + " = " + distance.get(b)
                );
            }
        }
        for (int node : new int[]{1, 2, 3, 2026}) {
            int da = distA.get(node);
            int db = distB.get(node);

            int x = (da - db + sideLength - 1) / 2;
            int y = (da + db - (sideLength - 1)) / 2;

            System.out.println(
                "ID = " + node +
                ", dA = " + da +
                ", dB = " + db +
                ", Grid = (" + x + ", " + y + ")"
            );
        }
        int targetId = 2026;

        int da = distA.get(targetId);
        int db = distB.get(targetId);

        int gridX = (da - db + sideLength - 1) / 2;
        int gridY = (da + db - (sideLength - 1)) / 2;

        int actualX = gridX + offsetX;
        int actualY = offsetY - gridY;

        System.out.println(
            "ID 2026 實際座標：(" + actualX + ", " + actualY + ")"
        );
    }
    private static List<String> parseInput(String filePath) throws Exception {
        List<String> data = new ArrayList<>();
        File file = new File(filePath);
        if (file.exists()) {
            try (Scanner sc = new Scanner(file)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    data.add(line);
                }
            }
        } else {
            System.out.println("Input file not found: " + filePath);
        }
        return data;
    }
    private static boolean isNumeric(String str) {
        if (str == null || str.isBlank()) return false;
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static Map<Integer, Integer> bfs(Map<Integer, Set<Integer>> graph, int start) {
        Queue<Integer> q = new ArrayDeque<>();
        Map<Integer, Integer> distance = new HashMap<>();

        // 起始距離 0
        q.offer(start);
        distance.put(start, 0);

        while (!q.isEmpty()) {
            int curr = q.poll();
            for (int neighbor : graph.get(curr)) {
                // 尚未拜訪過的節點
                if (!distance.containsKey(neighbor)) {
                    distance.put(neighbor, distance.get(curr) + 1);
                    q.offer(neighbor);
                }
            }
        }
        return distance;
    }
}
