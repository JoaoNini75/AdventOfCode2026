import com.microsoft.z3.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.function.Supplier;

public class Day07 {

    private enum TYPE {
        FOUND, RELATIVE, BETWEEN
    }

    private static class Coords2D {
        public int x, y;

        public Coords2D(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return "Coords2D{" +
                    "x=" + x +
                    ", y=" + y +
                    '}';
        }
    }

    private static class LocationInfo {
        public TYPE type;

        // if type == found
        public Coords2D coordinates;

        // if type == relative
        public Coords2D relativeCoords;
        public String relativeLocation;

        // if type == between
        public String betweenLocation1;
        public String betweenLocation2;

        // found
        public LocationInfo(Coords2D coordinates) {
            this.type = TYPE.FOUND;
            this.coordinates = coordinates;
        }

        // between
        public LocationInfo(String betweenLocation1, String betweenLocation2) {
            this.type = TYPE.BETWEEN;
            this.betweenLocation1 = betweenLocation1;
            this.betweenLocation2 = betweenLocation2;
        }

        // relative
        public LocationInfo(Coords2D relativeCoords, String relativeLocation) {
            this.type = TYPE.RELATIVE;
            this.relativeCoords = relativeCoords;
            this.relativeLocation = relativeLocation;
        }

        @Override
        public String toString() {
            return "LocationInfo{" +
                    "type=" + type +
                    ", coordinates=" + coordinates +
                    ", relativeCoords=" + relativeCoords +
                    ", relativeLocation='" + relativeLocation + '\'' +
                    ", betweenLocation1='" + betweenLocation1 + '\'' +
                    ", betweenLocation2='" + betweenLocation2 + '\'' +
                    '}';
        }
    }

    private static class PointVariables {
        public RealExpr x;
        public RealExpr y;

        public PointVariables(Context ctx, String name) {
            this.x = ctx.mkRealConst(name + "_x");
            this.y = ctx.mkRealConst(name + "_y");
        }
    }

    // key: location name, value: list of the several infos about the location
    private static final Map<String, List<LocationInfo>> locations = new HashMap<>();

    void main() {
        readFile();

        String result1 = timeExecution(Day07::solve1);
        System.out.println("Part 1 solution: " + result1);

        String result2 = timeExecution(Day07::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static String solve1() {
        Coords2D shovelCoords = findLocation("SHOVEL");
        return shovelCoords.x + "," + shovelCoords.y;
    }

    private static Coords2D findLocation(String locationName) {
        LocationInfo locationInfo = locations.get(locationName).getFirst();

        return switch (locationInfo.type) {
            case FOUND -> locationInfo.coordinates;
            case RELATIVE -> calculatePoint(findLocation(locationInfo.relativeLocation), locationInfo.relativeCoords);
            case BETWEEN -> findMidpoint(findLocation(locationInfo.betweenLocation1),
                    findLocation(locationInfo.betweenLocation2));
        };
    }

    private static Coords2D calculatePoint(Coords2D relativeLocation, Coords2D relativeCoords) {
        return new Coords2D(relativeLocation.x + relativeCoords.x, relativeLocation.y + relativeCoords.y);
    }

    private static Coords2D findMidpoint(Coords2D p1, Coords2D p2) {
        return new Coords2D((p1.x + p2.x) / 2,  (p1.y + p2.y) / 2);
    }

    private static String solve2() {
        final Map<String, PointVariables> variables = new HashMap<>();

        try (Context ctx = new Context()) {
            Solver solver = ctx.mkSolver();

            // Declare unknown variables
            for (Map.Entry<String, List<LocationInfo>> location : locations.entrySet()) {
                String locationName = location.getKey();
                variables.put(locationName, new PointVariables(ctx, locationName));

                for (LocationInfo locationInfo : location.getValue()) {
                    if (locationInfo.type == TYPE.RELATIVE) {
                        variables.computeIfAbsent(locationInfo.relativeLocation,
                                (key) -> new PointVariables(ctx, key));
                    } else if (locationInfo.type == TYPE.BETWEEN) {
                        variables.computeIfAbsent(locationInfo.betweenLocation1,
                                (key) -> new PointVariables(ctx, key));
                        variables.computeIfAbsent(locationInfo.betweenLocation2,
                                (key) -> new PointVariables(ctx, key));
                    }
                }
            }

            // Add constraints
            for (Map.Entry<String, List<LocationInfo>> location : locations.entrySet()) {
                String locationName = location.getKey();

                for (LocationInfo locationInfo : location.getValue()) {
                    switch (locationInfo.type) {
                        case FOUND -> addFoundConstraint(ctx, solver, variables, locationName, locationInfo);
                        case RELATIVE -> addRelativeConstraint(ctx, solver, variables, locationName, locationInfo);
                        case BETWEEN -> addBetweenConstraint(ctx, solver, variables, locationName, locationInfo);
                    }
                }
            }

            // Ask Z3 to solve
            Status status = solver.check();
            if (status == Status.SATISFIABLE) {
                Model model = solver.getModel();
                String x_x = String.valueOf(model.eval(variables.get("X").x, true));
                String x_y = String.valueOf(model.eval(variables.get("X").y, true));
                return x_x + "," + x_y;
            } else {
                System.out.println("Status: " + status);
                return "No solution found";
            }
        }
    }

    private static void addFoundConstraint(Context ctx, Solver solver, Map<String, PointVariables> variables,
                                           String locationName, LocationInfo locationInfo) {
        solver.add(ctx.mkEq(
                variables.get(locationName).x,
                ctx.mkReal(locationInfo.coordinates.x)
        ));

        solver.add(ctx.mkEq(
                variables.get(locationName).y,
                ctx.mkReal(locationInfo.coordinates.y)
        ));
    }

    private static void addRelativeConstraint(Context ctx, Solver solver, Map<String, PointVariables> variables,
                                              String locationName, LocationInfo locationInfo) {
        solver.add(ctx.mkEq(
                variables.get(locationName).x,
                ctx.mkAdd(
                        variables.get(locationInfo.relativeLocation).x,
                        ctx.mkReal(locationInfo.relativeCoords.x)
                )
        ));

        solver.add(ctx.mkEq(
                variables.get(locationName).y,
                ctx.mkAdd(
                        variables.get(locationInfo.relativeLocation).y,
                        ctx.mkReal(locationInfo.relativeCoords.y)
                )
        ));
    }

    private static void addBetweenConstraint(Context ctx, Solver solver, Map<String, PointVariables> variables,
                                             String locationName, LocationInfo locationInfo) {
        solver.add(ctx.mkEq(
                variables.get(locationName).x,
                ctx.mkDiv(
                        ctx.mkAdd(
                                variables.get(locationInfo.betweenLocation1).x,
                                variables.get(locationInfo.betweenLocation2).x
                        ),
                        ctx.mkReal(2)
                )
        ));

        solver.add(ctx.mkEq(
                variables.get(locationName).y,
                ctx.mkDiv(
                        ctx.mkAdd(
                                variables.get(locationInfo.betweenLocation1).y,
                                variables.get(locationInfo.betweenLocation2).y
                        ),
                        ctx.mkReal(2)
                )
        ));
    }

    private static void treatInput(String line) {
        String locationName;
        LocationInfo locationInfo;

        if (line.contains("at")) { // found

            String[] relevantParts = line.split(" is at ");
            locationName = relevantParts[0];
            String[] coordinates = relevantParts[1].split(",");

            locationInfo = new LocationInfo(new Coords2D(
                    Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1])));

        } else if (line.contains("between")) { // between

            String[] relevantParts = line.split(" is between ");
            locationName = relevantParts[0];
            String[] betweenNames = relevantParts[1].split(" and ");

            locationInfo = new LocationInfo(betweenNames[0], betweenNames[1]);

        } else { // relative

            String[] relevantParts = line.split(" is ");
            locationName = relevantParts[0];
            String[] secondPart = relevantParts[1].split(" from ");
            String[] relativeLocationCoords = secondPart[0].split(",");
            String relativeLocationName = secondPart[1];

            locationInfo = new LocationInfo(new Coords2D(Integer.parseInt(relativeLocationCoords[0]),
                    Integer.parseInt(relativeLocationCoords[1])), relativeLocationName);

        }

        List<LocationInfo> locationInfoList = locations.getOrDefault(locationName, new ArrayList<>());
        locationInfoList.add(locationInfo);
        locations.put(locationName, locationInfoList);
    }

    private static void readFile() {
        String filename = Day07.class.getCanonicalName().toLowerCase() + ".txt";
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
