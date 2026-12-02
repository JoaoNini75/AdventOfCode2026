import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.function.Supplier;

public class Day02 {

    private static final List<Character> WAYPOINTS = Arrays.asList('r', 'o', 'y', 'g', 'b', 'v');

    private static char[] input;

    void main() {
        readFile(getInputFilename());

        int result1 = timeExecution(Day02::solve1);
        System.out.println("Puzzle 1 solution: " + result1);

        int result2 = timeExecution(Day02::solve2);
        System.out.println("Puzzle 2 solution: " + result2);
    }

    private static int solve1() {
        int distance = 0;
        int currIdx = 0;
        int nextIdx;

        for (char nextWaypoint : input) {
            nextIdx = WAYPOINTS.indexOf(nextWaypoint);
            distance += getDistanceIndexes(currIdx, nextIdx);
            currIdx = nextIdx;
        }

        return distance;
    }

    private static int solve2() {
        final int[] waypointTypeCount = new int[WAYPOINTS.size()];

        for (char nextWaypoint : input) {
            waypointTypeCount[WAYPOINTS.indexOf(nextWaypoint)]++;
        }

        int distance = 0;
        int currIdx = 0;
        int nextWaypointTypeIdx;

        while (!areAllWaypointsVisited(waypointTypeCount)) {
            nextWaypointTypeIdx = getNextWaypointTypeIdx(currIdx, waypointTypeCount);
            distance += getDistanceIndexes(currIdx, nextWaypointTypeIdx) +
                    (waypointTypeCount[nextWaypointTypeIdx] - 1) * WAYPOINTS.size();
            waypointTypeCount[nextWaypointTypeIdx] = 0;
            currIdx = nextWaypointTypeIdx;
        }

        return distance;
    }

    private static int getNextWaypointTypeIdx(int currIdx, int[] waypointTypeCount) {
        int maxDistanceIdx = 0;
        int maxDistance = 0;

        for (int nextIdx = 0; nextIdx < waypointTypeCount.length; nextIdx++) {
            int typeCount = waypointTypeCount[nextIdx];
            if (typeCount == 0) {
                continue;
            }

            int distanceIndexes = getDistanceIndexes(currIdx, nextIdx);

            if (distanceIndexes == WAYPOINTS.size()) {
                return nextIdx;
            }

            if (distanceIndexes > maxDistance) {
                maxDistanceIdx = nextIdx;
                maxDistance = distanceIndexes;
            }
        }

        return maxDistanceIdx;
    }

    private static int getDistanceIndexes(int currIdx, int nextIdx) {
        if (currIdx == nextIdx) {
            return WAYPOINTS.size();
        } else if (currIdx < nextIdx) {
            return nextIdx - currIdx;
        } else {
            return WAYPOINTS.size() - (currIdx - nextIdx);
        }
    }

    private static boolean areAllWaypointsVisited(int[] waypointTypeCount) {
        for (int waypointCount : waypointTypeCount) {
            if (waypointCount > 0) {
                return false;
            }
        }

        return true;
    }

    private static void treatInput(String line) {
        input = line.toCharArray();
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
        return Day02.class.getCanonicalName().toLowerCase() + ".txt";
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
