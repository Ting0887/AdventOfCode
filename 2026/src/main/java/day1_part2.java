import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class day1_part2 {
    public static void main(String[] args) throws Exception {
        // input text file
        // D:\AdventOfCode\2026\testInput\input_2.txt
        String inputFilePath = "D:\\AdventOfCode\\2026\\testInput\\input_1.txt";
        HashMap<Integer, Integer> numberMap = buildFrequencyMap(inputFilePath);
        // find least 3 frequent numbers
        List<Map.Entry<Integer, Integer>> sortedEntries = new ArrayList<>(numberMap.entrySet());
        sortedEntries.sort((e1, e2) -> e1.getValue().compareTo(e2.getValue()));
        System.out.println("3 least frequent numbers:");
        for (int i = 0; i < Math.min(3, sortedEntries.size()); i++) {
            Map.Entry<Integer, Integer> entry = sortedEntries.get(i);
            System.out.println("Number: " + entry.getKey() + ", Frequency: " + entry.getValue());
        }
        System.out.println("Product of 3 least frequent numbers: " + (sortedEntries.size() >= 3 ? sortedEntries.get(0).getKey() * sortedEntries.get(1).getKey() * sortedEntries.get(2).getKey() : "Not enough unique numbers"));
    }
    private static List<Integer> parseInputFile(String inputFilePath) throws Exception {
        List<Integer> numbersList = new ArrayList<>();
        File file = new File(inputFilePath);
        if (file.exists()) {
            try (Scanner sc = new Scanner(file)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine();
                    String[] parts = line.split("   ");
                    for (String part : parts) {
                        int num = Integer.parseInt(part.trim());
                        numbersList.add(num);
                    }

                }
            }
        } else {
            System.out.println("Input file not found: " + inputFilePath);
        }
        return numbersList;
    }

    private static HashMap<Integer, Integer> buildFrequencyMap(String inputFilePath) throws Exception {
        HashMap<Integer, Integer> frequencyMap = new HashMap<>();
        List<Integer> numbers = parseInputFile(inputFilePath);
        for (int num : numbers) {
            frequencyMap.put(num, frequencyMap.getOrDefault(num, 0) + 1);
        }
        return frequencyMap;
    }
}
