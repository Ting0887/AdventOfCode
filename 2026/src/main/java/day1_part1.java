import java.io.File;
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class day1_part1 {
    public static void main(String[] args) throws Exception {
        // input text file
        // D:\AdventOfCode\2026\testInput\input_1.txt
        String inputFilePath = "D:\\AdventOfCode\\2026\\testInput\\input_1.txt";
        HashMap<Integer, Integer> numberMap = buildFrequencyMap(inputFilePath);
        // find 3 most frequent numbers
        List<Map.Entry<Integer, Integer>> sortedEntries = new ArrayList<>(numberMap.entrySet());
        sortedEntries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));
        System.out.println("3 most frequent numbers:");
        for (int i = 0; i < Math.min(3, sortedEntries.size()); i++) {
            Map.Entry<Integer, Integer> entry = sortedEntries.get(i);
            System.out.println("Number: " + entry.getKey() + ", Frequency: " + entry.getValue());
        }
        // multiply the 3 most frequent numbers
        int product = 1;
        for (int i = 0; i < Math.min(3, sortedEntries.size()); i++) {
            product *= sortedEntries.get(i).getKey();
        }
        System.out.println("Product of 3 most frequent numbers: " + product);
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
