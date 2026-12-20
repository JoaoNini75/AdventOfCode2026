import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.function.Supplier;

public class Day10 {

    record Coords2D(int row, int col) {}

    record Candidate(int instructions, Coords2D coords) {}

    record RegionCandidate(int instructions, List<Coords2D> robots) {}

    private static class Region {
        public List<Coords2D> robots;
        public List<List<Character>> map;

        public Region() {
            this.robots = new ArrayList<>();
            this.map = new ArrayList<>();
        }
    }

    private static final char ROBOT = '@';
    private static final char SHELTER = 'S';
    private static final char CRYSTAL = '#';
    private static final char PATH = '.';

    private static final Coords2D[] DIRECTIONS = new Coords2D[] {
            new Coords2D(-1, 0), // top
            new Coords2D(0, 1), // right
            new Coords2D(1, 0), // bottom
            new Coords2D(0, -1), // left
    };

    private static final List<Region> input = new ArrayList<>();

    void main() {
        input.add(new Region());
        readFile();

        long result1 = timeExecution(Day10::solve1);
        System.out.println("Part 1 solution: " + result1);

        long result2 = timeExecution(Day10::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static long solve1() {
        long totalInstructions = 1L;

        for (Region region : input) {
            long regionInstructions = 0L;

            for (Coords2D robot : region.robots) {
                int robotInstructions = calculateRobotMinInstructions(robot, region.map);
                //System.out.println("\nRobot instructions: " + robotInstructions);
                regionInstructions += robotInstructions;
            }

            //System.out.println("\n-> Region instructions: " + regionInstructions);
            totalInstructions *= regionInstructions;
        }

        return totalInstructions;
    }

    private static long solve2() {
        long totalInstructions = 1L;

        for (Region region : input) {
            long regionInstructions = calculateRegionMinInstructions(region);
            System.out.println("\n-> Region instructions: " + regionInstructions);
            totalInstructions *= regionInstructions;
        }

        return totalInstructions;
    }

    private static void printRegionMap(List<List<Character>> map) {
        System.out.println("\n");

        for (List<Character> list : map) {
            for (char c : list) {
                System.out.print(c);
            }
            System.out.println();
        }
    }

    private static long calculateRegionMinInstructions(Region region) {
        //printRegionMap(map);

        Queue<RegionCandidate> queue = new ArrayDeque<>();
        queue.add(new RegionCandidate(0, region.robots));

        Set<List<Coords2D>> visited = new HashSet<>();
        RegionCandidate current;

        while (!queue.isEmpty()) {
            current = queue.poll();

            //System.out.print("Current: " + current.coords + " instructions=" + current.instructions + " children: ");

            if (visited.contains(current.robots)) {
                continue;
            }

            int childrenCount = 0;

            // TODO: change this loop to nested loops
            // add to queue condition: not in visited
            // move logic: move in given direction, but, if crystal, stay
            for (Coords2D coordsDelta : DIRECTIONS) {
                Coords2D candidateCoords = new Coords2D(current.coords.row + coordsDelta.row,
                        current.coords.col + coordsDelta.col);
                char candidateTileType = map.get(candidateCoords.row).get(candidateCoords.col);

                if (candidateTileType == SHELTER) {
                    return current.instructions + 1;
                }

                if (candidateTileType == PATH && !visited.contains(candidateCoords)) {
                    childrenCount++;
                    queue.add(new Candidate(current.instructions + 1, candidateCoords));
                }
            }

            //System.out.println(childrenCount);

            visited.add(current.robots);
        }

        throw new IllegalStateException("Shelters not found");
    }

    private static int calculateRobotMinInstructions(Coords2D robotPos, List<List<Character>> map) {
        //printRegionMap(map);

        Queue<Candidate> queue = new ArrayDeque<>();
        queue.add(new Candidate(0, robotPos));

        Set<Coords2D> visited = new HashSet<>();
        Candidate current;

        while (!queue.isEmpty()) {
            current = queue.poll();

            //System.out.print("Current: " + current.coords + " instructions=" + current.instructions + " children: ");

            if (visited.contains(current.coords)) {
                continue;
            }

            int childrenCount = 0;

            for (Coords2D coordsDelta : DIRECTIONS) {
                Coords2D candidateCoords = new Coords2D(current.coords.row + coordsDelta.row,
                        current.coords.col + coordsDelta.col);
                char candidateTileType = map.get(candidateCoords.row).get(candidateCoords.col);

                if (candidateTileType == SHELTER) {
                    return current.instructions + 1;
                }

                if (candidateTileType == PATH && !visited.contains(candidateCoords)) {
                    childrenCount++;
                    queue.add(new Candidate(current.instructions + 1, candidateCoords));
                }
            }

            //System.out.println(childrenCount);

            visited.add(current.coords);
        }

        throw new IllegalStateException("Shelter not found");
    }

    private static void treatInput(String line) {
        if (line.isEmpty()) {
            input.add(new Region());
        } else {
            // add map
            char[] lineCharArray = line.toCharArray();
            List<Character> lineChars = new ArrayList<>(line.length());

            for (char lineChar : lineCharArray) {
                lineChars.add(lineChar);
            }

            input.getLast().map.add(lineChars);

            // add the coords of the robots at current line
            final int currRow = input.getLast().map.size() - 1;
            List<Integer> robotCols = getRobotCols(line);

            for (int robotCol : robotCols) {
                input.getLast().robots.add(new Coords2D(currRow, robotCol));
            }
        }
    }

    private static List<Integer> getRobotCols(String line) {
        List<Integer> indexes = new ArrayList<>();

        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == Day10.ROBOT) {
                indexes.add(i);
            }
        }

        return indexes;
    }

    private static void readFile() {
        String filename = Day10.class.getCanonicalName().toLowerCase() + ".txt";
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
