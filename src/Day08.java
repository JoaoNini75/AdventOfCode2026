import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.function.Supplier;

public class Day08 {

    private static String seed;
    private static int pwdStart;
    private static int pwdLength;

    void main() {
        readFile();

        String result1 = timeExecution(Day08::solve1);
        System.out.println("Part 1 solution: " + result1);

        String result2 = timeExecution(Day08::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static String solve1() {
        final int neededLength = pwdStart + pwdLength;
        StringBuilder seedSb = new StringBuilder(seed);
        int step = 1;
        String toAppend;

        while (seedSb.length() < neededLength) {
            toAppend = seedSb.substring(step - 1, step - 1 + step);
            seedSb.append(new StringBuilder(toAppend).reverse());
            step++;
        }

        return seedSb.substring(pwdStart - 1, neededLength - 1);
    }

    private static String solve2() {
        final long actualPwdStart = 100000000000000L + pwdStart - 1L;
        final long pwdFinish = actualPwdStart + pwdLength;
        StringBuilder password = new StringBuilder();

        for (long idx = actualPwdStart; idx < pwdFinish; idx++) {
            password.append(findCharAt(idx));
        }

        return password.toString();
    }

    private static char findCharAt(long idx) {
        // get the source index of the current source index until it is part of the original seed
        while (idx >= seed.length()) {
            idx = findSourceIndex(idx, findIndexStep(idx));
        }

        return seed.charAt((int) idx);
    }

    /*
        step n creates the block between
        L + n(n-1) / 2 (inclusive) and
        L + n(n+1) / 2 (exclusive)

        how far into the appended portion of the string idx is: x = i - L,
        where i is the index and L the original seed length.

        the formula to solve this with quadratic formula:
        n = | (root(1 + 8x) + 1) / 2 |

        we could also use binary search, but that approach's time complexity is
        O(log n) and this one is O(1).
     */
    private static long findIndexStep(long idx) {
        final long x = idx - seed.length();
        return (long) Math.abs((Math.sqrt(1 + 8 * x) + 1) / 2);
    }

    /*
        sourceIndex = 2n - 2 - (i - start)
        start = L + n(n-1) / 2

        n: the current step (step)
        i: the index to find its source index (idx)
        start: the index where the block created in step n begins
        L: original seed length
     */
    private static long findSourceIndex(long idx, long step) {
        long start = seed.length() + (step * (step - 1)) / 2;
        return 2 * step - 2 - (idx - start);
    }

    private static void treatInput(String line) {
        if (line.contains("Seed")) {
            seed = line.split(": ")[1];
        } else if (line.contains("start")) {
            pwdStart = Integer.parseInt(line.split(": ")[1]);
        } else if (line.contains("length")) {
            pwdLength = Integer.parseInt(line.split(": ")[1]);
        }
    }

    private static void readFile() {
        String filename = Day08.class.getCanonicalName().toLowerCase() + ".txt";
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
