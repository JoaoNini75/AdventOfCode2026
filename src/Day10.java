import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.function.Supplier;

public class Day10 {

    record Coords2D(int row, int col) {}

    record Candidate(int instructions, Coords2D coords) {}

    record RegionCandidateBFS(int instructions, List<Coords2D> robots) {}

    record RegionCandidateAStar(double f, int g, double h, List<Coords2D> robots) {}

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
                int robotInstructions = calculateRobotMinInstructionsBFS(robot, region.map);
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
            long regionInstructions = calculateRegionMinInstructionsAStar(region);
            //System.out.println("Region instructions: " + regionInstructions + "\n");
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

    private static long calculateRegionMinInstructionsAStar(Region region) {
        PriorityQueue<RegionCandidateAStar> openList =
                new PriorityQueue<>(Comparator.comparingDouble(RegionCandidateAStar::f));
        openList.add(new RegionCandidateAStar(0.0, 0, 0.0, region.robots));

        Map<List<Coords2D>, Integer> bestG = new HashMap<>();
        bestG.put(region.robots, 0);

        Map<Coords2D, Long> cache = new HashMap<>();

        while (!openList.isEmpty()) {
            RegionCandidateAStar current = openList.poll();

            if (current.g != bestG.get(current.robots)) {
                continue;
            }

            if (areAllRobotsInShelters(region.map, current.robots)) {
                //System.out.println("Cache final size: " + cache.size());
                return current.g;
            }

            for (Coords2D delta : DIRECTIONS) {
                List<Coords2D> candidateCoords = calculateCandidateCoords(current.robots, delta, region.map);

                int candidateG = current.g + 1;
                Integer previousG = bestG.get(candidateCoords);

                if (previousG == null || candidateG < previousG) {
                    bestG.put(candidateCoords, candidateG);

                    double candidateH = calculateHeuristic(candidateCoords, region.map, cache);
                    double candidateF = candidateG + candidateH;

                    openList.add(new RegionCandidateAStar(candidateF,
                            candidateG, candidateH, candidateCoords));
                }
            }
        }

        throw new IllegalStateException("Shelters not found");
    }

    private static long calculateHeuristic(List<Coords2D> robots,
                                           List<List<Character>> map, Map<Coords2D, Long> cache) {

        long h = 0;

        for (Coords2D robotPos : robots) {
            Long cachedH = cache.get(robotPos);
            long robotMinInstructions;

            if (cachedH != null) {
                robotMinInstructions = cachedH;
            } else {
                robotMinInstructions = calculateRobotMinInstructionsBFS(robotPos, map);
                cache.put(robotPos, robotMinInstructions);
            }

            h = Math.max(h, robotMinInstructions);
        }

        return h;
    }

    // "works" but it is too slow / throws OutOfMemoryError if regions are large
    private static long calculateRegionMinInstructionsBFS(Region region) {
        Queue<RegionCandidateBFS> queue = new ArrayDeque<>();
        queue.add(new RegionCandidateBFS(0, region.robots));

        Set<List<Coords2D>> visited = new HashSet<>();
        visited.add(region.robots);

        while (!queue.isEmpty()) {
            RegionCandidateBFS current = queue.poll();

            for (Coords2D delta : DIRECTIONS) {
                List<Coords2D> candidateCoords = calculateCandidateCoords(current.robots, delta, region.map);

                if (areAllRobotsInShelters(region.map, candidateCoords)) {
                    return current.instructions + 1;
                }

                if (visited.add(candidateCoords)) {
                    queue.add(new RegionCandidateBFS(current.instructions + 1, candidateCoords));
                }
            }
        }

        throw new IllegalStateException("Shelters not found");
    }

    private static List<Coords2D> calculateCandidateCoords(List<Coords2D> current,
                                                           Coords2D delta, List<List<Character>> map) {

        List<Coords2D> candidateCoords = new ArrayList<>();

        for (Coords2D currRobotPos : current) {
            Coords2D newRobotPos = new Coords2D(currRobotPos.row + delta.row, currRobotPos.col + delta.col);
            char newRobotTileType = getCandidateTileType(map, newRobotPos);
            Coords2D actualNewRobotPos;

            if (newRobotTileType == CRYSTAL) {
                actualNewRobotPos = currRobotPos;
            } else {
                actualNewRobotPos = newRobotPos;
            }

            candidateCoords.add(actualNewRobotPos);
        }

        return candidateCoords;
    }

    private static boolean areAllRobotsInShelters(List<List<Character>> map, List<Coords2D> candidateCoords) {
        for (Coords2D robotCoords : candidateCoords) {
            if (map.get(robotCoords.row).get(robotCoords.col) != SHELTER) {
                return false;
            }
        }

        return true;
    }

    private static int calculateRobotMinInstructionsBFS(Coords2D robotPos, List<List<Character>> map) {
        //printRegionMap(map);

        if (getCandidateTileType(map, robotPos) == SHELTER) {
            return 0;
        }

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

           // int childrenCount = 0;

            for (Coords2D coordsDelta : DIRECTIONS) {
                Coords2D candidateCoords = new Coords2D(current.coords.row + coordsDelta.row,
                        current.coords.col + coordsDelta.col);
                char candidateTileType = getCandidateTileType(map, candidateCoords);

                if (candidateTileType == SHELTER) {
                    return current.instructions + 1;
                }

                if ((candidateTileType == PATH || candidateTileType == ROBOT) &&
                        !visited.contains(candidateCoords)) {
                    //childrenCount++;
                    queue.add(new Candidate(current.instructions + 1, candidateCoords));
                }
            }

            //System.out.println(childrenCount);

            visited.add(current.coords);
        }

        throw new IllegalStateException("Shelter not found");
    }

    private static char getCandidateTileType(List<List<Character>> map, Coords2D coordinates) {
        return map.get(coordinates.row).get(coordinates.col);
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
            if (line.charAt(i) == ROBOT) {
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
