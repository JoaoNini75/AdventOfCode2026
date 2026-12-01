import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.stream.Collectors;

public class Day01 {

    private static final int INPUT_LEN = 1970;

    private static final String[] inputList = new String[INPUT_LEN];
    private static int inputIdx = 0;

    void main() {
        readFile(getInputFilename());
        System.out.println("Puzzle 1 solution: " + solve1());
        System.out.println("Puzzle 2 solution: " + solve2());
    }

    private static int solve1() {
        Map<String, Integer> ids = new HashMap<>();

        for (String id : inputList) {
            ids.put(id, ids.getOrDefault(id, 0) + 1);
        }

        ids = sortByValue(ids, true);

        int result = 1;
        int count = 0;

        for (Map.Entry<String, Integer> entry : ids.entrySet()) {
            if (count == 3) {
                break;
            }

            result *= Integer.parseInt(entry.getKey());
            count++;
        }

        return result;
    }

    private static Map<String, Integer> sortByValue(Map<String, Integer> map, boolean reverseOrder) {
        return map.entrySet().stream()
                .sorted(reverseOrder
                        ? Map.Entry.<String, Integer>comparingByValue().reversed()
                        : Map.Entry.comparingByValue())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, _) -> e1,
                        LinkedHashMap::new
                ));
    }

    private static void printMapEntries(Map<String, Integer> map) {
        System.out.println("-------------");

        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }

        System.out.println("-------------");
    }

    private static int solve2() {
        Map<String, Integer> ids = new HashMap<>();

        for (String id : inputList) {
            ids.put(id, ids.getOrDefault(id, 0) + 1);
        }

        ids = sortByValue(ids, false);

        int result = 1;
        int count = 0;

        for (Map.Entry<String, Integer> entry : ids.entrySet()) {
            if (count == 3) {
                break;
            }

            result *= Integer.parseInt(entry.getKey());
            count++;
        }

        return result;
    }

    private static void treatInput(String line) {
        inputList[inputIdx++] = line;
    }

    private static void readFile(String filename) {
        File myObj = new File(System.getProperty("user.dir") + "/input/" + filename);

        try (Scanner myReader = new Scanner(myObj)) {
            while (myReader.hasNextLine()) {
                treatInput(myReader.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred while trying to read " + filename);
        }
    }

    private static String getInputFilename() {
        return Day01.class.getCanonicalName().toLowerCase() + ".txt";
    }

}
