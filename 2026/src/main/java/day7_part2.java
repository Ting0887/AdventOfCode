import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class day7_part2 {
    public static void main(String[] args) throws Exception {
        String filePath = "D:\\AdventOfCode\\2026\\testInput\\input_7.txt";
        List<String> data = parseInput(filePath);
        Map<String, String> rules = buildRules(data);
        Map<String, Point> resolved = new HashMap<>();
        Set<String> visiting = new HashSet<>();

        try {
            Point shovel = resolve("X", rules, resolved, visiting);
            System.out.println("SHOVEL is at " + shovel);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static Map<String, String> buildRules(List<String> data) {
        Map<String, String> rules = new HashMap<>();
        for (String rawLine : data) {
            String line = rawLine.replaceAll("\\.$", "").strip();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+is\\s+", 2);
            if (parts.length == 2) {
                String name = parts[0].strip();
                rules.put(name, line);
            }
        }
        return rules;
    }

    private static Point resolve(
        String name,
        Map<String, String> rules,
        Map<String, Point> resolved,
        Set<String> visiting
    ) {
        if (resolved.containsKey(name)) {
            return resolved.get(name);
        }
        if (!rules.containsKey(name)) {
            throw new IllegalArgumentException("找不到位置規則：" + name);
        }
        if (!visiting.add(name)) {
            throw new IllegalArgumentException("偵測到循環參照：" + name);
        }

        String rule = rules.get(name);
        Point point;
        if (rule.contains(" is at ")) {
            String[] coordinate = rule.split(" is at ", 2)[1].split(",", 2);
            point = new Point(
                Double.parseDouble(coordinate[0].strip()),
                Double.parseDouble(coordinate[1].strip())
            );
        } else if (rule.contains(" is between ")) {
            String[] endpoints =
                rule.split(" is between ", 2)[1].split("\\s+and\\s+", 2);
            Point p1 = resolve(endpoints[0].strip(), rules, resolved, visiting);
            Point p2 = resolve(endpoints[1].strip(), rules, resolved, visiting);
            point = new Point((p1.x + p2.x) / 2.0, (p1.y + p2.y) / 2.0);
        } else if (rule.contains(" is ") && rule.contains(" from ")) {
            String[] parts = rule.split(" is ", 2)[1].split("\\s+from\\s+", 2);
            String[] delta = parts[0].split(",", 2);
            Point base = resolve(parts[1].strip(), rules, resolved, visiting);
            point = new Point(
                base.x + Double.parseDouble(delta[0].strip()),
                base.y + Double.parseDouble(delta[1].strip())
            );
        } else {
            throw new IllegalArgumentException("無法解析規則：" + rule);
        }

        visiting.remove(name);
        resolved.put(name, point);
        return point;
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

    private static class Point {
        final double x;
        final double y;

        Point(double x, double y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return formatCoordinate(x) + "," + formatCoordinate(y);
        }

        private static String formatCoordinate(double value) {
            if (value == Math.rint(value)) {
                return String.valueOf((long) value);
            }
            return String.format("%.6f", value);
        }
    }
}