import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.function.Supplier;

public class Day09 {

    private static final int ROWS = 140;
    private static final int COLS = 140;

    private static final char[][] mainboard = new char[ROWS][COLS];
    private static int inputIdx = 0;

    void main() {
        readFile();

        long result1 = timeExecution(Day09::solve1);
        System.out.println("Part 1 solution: " + result1);

        long result2 = timeExecution(Day09::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static long solve1() {
        deduceTraces();
        return calculateTotalPrintTime();
    }

    private static void deduceTraces() {
        // TODO
    }

    private static long calculateTotalPrintTime() {
        long time = 0;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                char trace = mainboard[row][col];
                if (trace != '.' && trace != '#') {
                    time += (long) getBasePrintTime(trace) * calculatePositionFactor(row, col);
                }
            }
        }

        return time;
    }

    private static int getBasePrintTime(char trace) {
        return switch (trace) {
            case '|' -> 2;
            case '-' -> 3;
            case 'F' -> 5;
            case '7' -> 7;
            case 'L' -> 11;
            case 'J' -> 13;
            default -> throw new IllegalArgumentException();
        };
    }

    private static int calculatePositionFactor(int row, int col) {
        return 1 + row + col * 1000;
    }

    private static long solve2() {
        return 0L; // TODO
    }

    private static void treatInput(String line) {
        mainboard[inputIdx++] = line.toCharArray();
    }

    private static void readFile() {
        String filename = Day09.class.getCanonicalName().toLowerCase() + ".txt";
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
