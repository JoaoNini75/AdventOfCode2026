import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.function.Supplier;

public class Day06 {

    private static class Light {
        private int x;
        private int y;
        private final Set<Integer> neighbours;

        public Light(int x, int y, Set<Integer> neighbours) {
            this.x = x;
            this.y = y;
            this.neighbours = neighbours;
        }

        public Set<Integer> getNeighbours() {
            return neighbours;
        }

        public int getY() {
            return y;
        }

        public void setY(int y) {
            this.y = y;
        }

        public int getX() {
            return x;
        }

        public void setX(int x) {
            this.x = x;
        }
    }

    private static final Map<Integer, Light> input = new HashMap<>();

    void main() {
        readFile();

        int result1 = timeExecution(Day06::solve1);
        System.out.println("Part 1 solution: " + result1);

        String result2 = timeExecution(Day06::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static int solve1() {
        // represents the distance to the nearest corner,
        // where the key is the light id and the value is the distance
        Map<Integer, Integer> cornerDistance = new HashMap<>();

        // queue to run the multi source bfs on
        Queue<Integer> queue = new ArrayDeque<>();

        // add the corners to the queue and distances to the map
        for (Map.Entry<Integer, Light> currLight : input.entrySet()) {
            int lightId = currLight.getKey();
            int lightConnections = currLight.getValue().getNeighbours().size();
            if (lightConnections == 2) {
                queue.add(lightId);
                cornerDistance.put(lightId, 0);
            }
        }

        // run multi source bfs
        int currId = -1;

        while (!queue.isEmpty()) {
            currId = queue.remove();

            for (int neighbourId : input.get(currId).getNeighbours()) {
                if (!cornerDistance.containsKey(neighbourId)) {
                    queue.add(neighbourId);
                    cornerDistance.put(neighbourId, cornerDistance.get(currId) + 1);
                }
            }
        }

        return currId;
    }

    private static String solve2() {
        setInitial3Coords();

        

        return "x,y";
    }

    private static void setInitial3Coords() {
        Light light1 = input.get(1);
        light1.setX(47);
        light1.setY(30);

        Light light2 = input.get(2);
        light2.setX(29);
        light2.setY(59);

        Light light3 = input.get(3);
        light3.setX(56);
        light3.setY(35);
    }

    private static void treatInput(String line) {
       String[] separatedLine = line.split("-");
       int currId = Integer.parseInt(separatedLine[0]);
       String[] connectionsStrings = separatedLine[1].split(",");

       // Build a bidirectional adjacency map
       for (String connectionString : connectionsStrings) {
           int otherId = Integer.parseInt(connectionString);
           safePut(currId, otherId);
           safePut(otherId, currId);
       }
    }

    private static void safePut(int id1, int id2) {
        if (!input.containsKey(id1)) {
            Set<Integer> id1Connections = new HashSet<>();
            input.put(id1, new Light(0, 0, id1Connections));
        }

        input.get(id1).getNeighbours().add(id2);
    }

    private static void readFile() {
        String filename = Day06.class.getCanonicalName().toLowerCase() + ".txt";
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
