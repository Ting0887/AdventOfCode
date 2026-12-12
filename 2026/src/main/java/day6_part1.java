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

public class day6_part1 {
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
        System.out.println(graph);
        // totalNode
        int cntNode = totalNode.size();
        System.out.println("total Node = " + cntNode);
        // sqrt side Length
        int sideLength = (int) Math.sqrt(cntNode);
        System.out.println("sqrt sideLength = " + sideLength);
        
        // n*n - 1 / 2
        int CenterNeighborNodeCnt = (cntNode - 1) / 2;
        int centerNode = 0;
        int minDistance = Integer.MAX_VALUE;
        for (Integer node : graph.keySet()) {
            int maxDistance = bfs(graph, node);
            System.out.println(
                "Node: " + node + 
                ", Max Distance: " + maxDistance
            );
            if (maxDistance < minDistance) {
                minDistance = maxDistance;
                centerNode = node;
            }
        }
        System.out.println("centerNode = " + centerNode);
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

    private static int bfs(Map<Integer, Set<Integer>> graph, int start) {
        Queue<Integer> q = new ArrayDeque<>();
        Map<Integer, Integer> d = new HashMap<>();

        // 起始距離 0
        q.offer(start);
        d.put(start, 0);

        int maxDistance = 0;
        while (!q.isEmpty()) {
            int curr = q.poll();
            int currDistance = d.get(curr);

            maxDistance = Math.max(maxDistance, currDistance);
            for (int neighbor : graph.get(curr)) {
                // 尚未拜訪過的節點
                if (!d.containsKey(neighbor)) {
                    d.put(neighbor, currDistance + 1);
                    q.offer(neighbor);
                }
            }
        }
        return maxDistance;
    }
}
