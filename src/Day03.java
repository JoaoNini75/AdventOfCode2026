import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.function.Supplier;

public class Day03 {

    private static final int INPUT_ROWS = 141;
    private static final int INPUT_COLS = 141;

    private static final boolean[][] input = new boolean[INPUT_ROWS][INPUT_COLS];
    private static int inputIdx = 0;

    void main() {
        readFile(getInputFilename());

        int result1 = timeExecution(Day03::solve1);
        System.out.println("Part 1 solution: " + result1);

        int result2 = timeExecution(Day03::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    /*
        Intuition and algorithm

        Start at (0,0), let's call that the current position.

        Find all squares from that position by growing 1 at a time each dimension:
        find if there is square made by points (0, 0) and (1,1), then (0, 0) and (2,2)...
        until we hit the border of the grid. (Do not forget to check the other 2 points!)

        Then, move to the column to the right and repeat the process:
        in this case, check (0, 1) and (1, 2), then (0, 1) and (2, 3)...
        repeat this for all columns in the line.

        Then, go to the next line and start checking each column, for every possible
        combination as described previously. Example of second line, first column check:
        find if there is square made by points (1, 0) and (2,1), then (1, 0) and (3,2)...

        Note: to make this more efficient, we can of course skip checking the current position
        if it does not have a tree.

        Time complexity:
        R = INPUT_ROWS
        C = INPUT_COLS
        O(R * C * min(R, C)), but since the input is a square:
        O(N^3)
    */
    private static int solve1() {
        int squares = 0;

        for (int row = 0; row < INPUT_ROWS; row++) {
            for (int col = 0; col < INPUT_COLS; col++) {
                squares += countSquaresAtCurrPos(row, col);
            }
        }

        return squares;
    }

    private static int countSquaresAtCurrPos(int row, int col) {
        if (!input[row][col]) {
            return 0;
        }

        final int currRow = row;
        final int currCol = col;
        int currPosSquares = 0;

        while (++row < INPUT_ROWS && ++col < INPUT_COLS) {
            if (input[row][col] && input[currRow][col] && input[row][currCol]) {
                currPosSquares++;
            }
        }

        return currPosSquares;
    }

    private static int solve2() {
        return 0;
    }

    private static void treatInput(String line) {
        for (int currCol = 0; currCol < line.length(); currCol++) {
            if (line.charAt(currCol) == '#') {
                input[inputIdx][currCol] = true;
            }
        }

        inputIdx++;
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
        return Day03.class.getCanonicalName().toLowerCase() + ".txt";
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
