import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Supplier;

public class Day04 {

    private static final int INPUT_LENGTH = 4006;

    private static final String[] input = new String[INPUT_LENGTH];
    private static int inputIdx = 0;

    void main() {
        readFile();

        int result1 = timeExecution(Day04::solve1);
        System.out.println("Part 1 solution: " + result1);

        int result2 = timeExecution(Day04::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static int solve1() {
        int totalInstructions = 0;

        for (String barcode : input) {
            System.out.println("barcode: " + barcode);
            int barcodeInstructionCount = countBarcodeInstructions(barcode);
            System.out.println(barcodeInstructionCount + "\n-------\n");
            totalInstructions += barcodeInstructionCount;
        }

        return totalInstructions;
    }

    private static int countBarcodeInstructions(String barcode) {
        final int barcodeLen = barcode.length();
        int currLen;
        String currInstruction;
        int compStartIdx;
        List<String> currLenInstructions;

        for (currLen = 1; currLen < barcodeLen; currLen++) {
            currInstruction = barcode.substring(0, currLen);
            compStartIdx = currLen;
            boolean foundMinInstructions = true;
            currLenInstructions = new ArrayList<>();

            while (compStartIdx + currLen <= barcodeLen) {
                String compInstruction = barcode.substring(compStartIdx, compStartIdx + currLen);
                boolean areInstructionsEquivalent = areInstructionsEquivalent(currInstruction, compInstruction);
                //System.out.println("curr: " + currInstruction);
                //System.out.println("comp: " + compInstruction);
                //System.out.println(areInstructionsEquivalent);

                if (areInstructionsEquivalent) {
                    currLenInstructions.add(compInstruction);
                    compStartIdx += currLen;
                } else {
                    foundMinInstructions = false;
                    break;
                }
            }

            String lastInstruction = barcode.substring(compStartIdx, barcodeLen);
            if (!lastInstruction.isEmpty() && !lastInstruction.equals("?")) {
                currLenInstructions.add(lastInstruction);
            }

            if (foundMinInstructions && areInstructionsEquivalent(currInstruction, lastInstruction) &&
                currLenInstructionsAreAllEquivalent(currLenInstructions)) {
                return currLen;
            }
        }

        return barcodeLen;
    }

    private static boolean currLenInstructionsAreAllEquivalent(List<String> currLenInstructions) {
        for (int i = 0; i < currLenInstructions.size(); i++) {
            for (int j = i+1; j < currLenInstructions.size(); j++) {
                if (!areInstructionsEquivalent(currLenInstructions.get(i), currLenInstructions.get(j))) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean areInstructionsEquivalent(String currInstruction, String compInstruction) {
        final int minLen = Math.min(currInstruction.length(), compInstruction.length());

        for (int i = 0; i < minLen; i++) {
            if (currInstruction.charAt(i) != compInstruction.charAt(i) &&
                    currInstruction.charAt(i) != '?' &&
                    compInstruction.charAt(i) != '?') {
                return false;
            }
        }

        return true;
    }

    private static int solve2() {
        StringBuilder unifiedBarcode = new StringBuilder();

        for (String barcode : input) {
            unifiedBarcode.append(barcode);
        }

        return countBarcodeInstructions(unifiedBarcode.toString());
    }

    private static void treatInput(String line) {
        input[inputIdx++] = line;
    }

    private static void readFile() {
        String filename = Day04.class.getCanonicalName().toLowerCase() + ".txt";
        File myObj = new File(System.getProperty("user.dir") + "/input/" + filename);

        try (Scanner myReader = new Scanner(myObj)) {
            while (myReader.hasNextLine()) {
                treatInput(myReader.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred while trying to read " + filename);
        }
    }

    public static <T> T timeExecution(Supplier<T> task) {
        long startTime = System.nanoTime();

        try {
            return task.get();
        } finally {
            long durationNanos = System.nanoTime() - startTime;
            double durationMillis = durationNanos / 1_000_000.0;
            System.out.printf("Execution took: %.3f ms%n", durationMillis);
        }
    }

}
