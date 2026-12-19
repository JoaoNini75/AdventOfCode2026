import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Supplier;

public class Day09 {

    enum Direction {
        TOP, BOTTOM, LEFT, RIGHT
    }

    enum PositionState {
        CONNECTION, OBSTRUCTION, DAMAGED
    }

    record Coords2D(int row, int col) {}

    private static final char OBSTRUCTION = '#';
    private static final char DAMAGED = '.';
    private static final char VERTICAL = '|';
    private static final char HORIZONTAL = '-';
    private static final char TOP_LEFT = 'F';
    private static final char TOP_RIGHT = '7';
    private static final char BOT_LEFT = 'L';
    private static final char BOT_RIGHT = 'J';

    private static final int ROWS = 140;
    private static final int COLS = 140;

    private static final char[][] mainboard = new char[ROWS][COLS];
    private static int inputIdx = 0;

    void main() {
        readFile();
        long result1 = timeExecution(Day09::solve1);
        System.out.println("Part 1 solution: " + result1);

        inputIdx = 0;
        readFile();
        long result2 = timeExecution(Day09::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static long solve1() {
        return solve(false);
    }

    private static long solve2() {
        return solve(true);
    }

    private static long solve(boolean isPart2) {
        deduceTrace(0, 0, isPart2);
        deduceTrace(0, COLS - 1, isPart2);
        deduceTrace(ROWS - 1, 0, isPart2);
        deduceTrace(ROWS - 1, COLS - 1, isPart2);

        while (findTraceToDeduce(isPart2)) {
            // Keep deducing until no more changes are possible.
        }

        return calculateTotalPrintTime();
    }

    private static void printMainboard() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                System.out.print(mainboard[row][col]);
            }
            System.out.println();
        }
    }

    private static boolean findTraceToDeduce(boolean isPart2) {
        boolean changedTrace = false;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (deduceTrace(row, col, isPart2)) {
                    changedTrace = true;
                }
            }
        }

        return changedTrace;
    }

    // deduce if 2 connections or 1 connection and 2 obstructions/edges
    private static boolean deduceTrace(int row, int col, boolean isPart2) {
        char trace = mainboard[row][col];

        if (trace != DAMAGED) {
            return false;
        }

        List<Direction> connections = new ArrayList<>();
        List<Direction> obstructions = new ArrayList<>();
        List<Direction> damaged = new ArrayList<>();

        PositionState topState = getPositionState(row, col, -1, 0);
        PositionState botState = getPositionState(row, col, 1, 0);
        PositionState leftState = getPositionState(row, col, 0, -1);
        PositionState rightState = getPositionState(row, col, 0, 1);

        updateTotalStates(topState, Direction.TOP, connections, obstructions, damaged);
        updateTotalStates(botState, Direction.BOTTOM, connections, obstructions, damaged);
        updateTotalStates(leftState, Direction.LEFT, connections, obstructions, damaged);
        updateTotalStates(rightState, Direction.RIGHT, connections, obstructions, damaged);

        if (!(connections.size() == 2 || (obstructions.size() == 2) ||
                (isPart2 && connections.size() == 1 && obstructions.size() == 1))) {
            return false;
        }

        if (connections.size() == 2) {
            mainboard[row][col] = updateTraceWith2Connections(connections);
        } else if (obstructions.size() == 2) {
            mainboard[row][col] = updateTraceWith2Obstructions(obstructions);
        } else { // isPart2 && connections.size() == 1 && obstructions.size() == 1
            return updateTraceWithLookahead(connections, obstructions, damaged, row, col);
        }

        return true;
    }

    /*
        Follow the connection trace until you reach a damaged position.
        If it's one of the 2 damaged tiles from before, pretend it's a wall and
        apply the "If you're next to two walls" rule.
        (essentially a one-step lookahead if you'd be forced to close a loop early).
     */
    private static boolean updateTraceWithLookahead(List<Direction> connections, List<Direction> obstructions,
                                                 List<Direction> damaged, int row, int col) {

        Coords2D nextDamaged = lookaheadNextDamagedPosition(row, col, connections.getFirst());
        Coords2D adjacentDamaged1 = getAdjacentPos(row, col, damaged.getFirst());
        Coords2D adjacentDamaged2 = getAdjacentPos(row, col, damaged.get(1));

        boolean nextDamagedIsAdjacent1 = nextDamaged.row == adjacentDamaged1.row &&
                nextDamaged.col == adjacentDamaged1.col;

        if (nextDamagedIsAdjacent1 ||
                (nextDamaged.row == adjacentDamaged2.row && nextDamaged.col == adjacentDamaged2.col)) {

            if (nextDamagedIsAdjacent1) {
                obstructions.add(damaged.getFirst());
            } else {
                obstructions.add(damaged.get(1));
            }

            mainboard[row][col] = updateTraceWith2Obstructions(obstructions);
            return true;
        }

        return false;
    }

    private static Coords2D lookaheadNextDamagedPosition(int row, int col, Direction lastDir) {
        Coords2D nextPosition = getAdjacentPos(row, col, lastDir);

        while (mainboard[nextPosition.row][nextPosition.col] != DAMAGED) {
            lastDir = getNextDirection(lastDir, nextPosition);
            nextPosition = getAdjacentPos(nextPosition.row, nextPosition.col, lastDir);
        }

        return nextPosition;
    }

    private static Direction getNextDirection(Direction lastDir, Coords2D nextPosition) {
        char nextTrace = mainboard[nextPosition.row][nextPosition.col];

        // invert direction, since what comes in is the inverse from the perspective of the nextTrace
        Direction invertedDir = switch (lastDir) {
            case TOP -> Direction.BOTTOM;
            case BOTTOM -> Direction.TOP;
            case LEFT -> Direction.RIGHT;
            case RIGHT -> Direction.LEFT;
        };

        return switch (nextTrace) {
            case VERTICAL -> invertedDir == Direction.BOTTOM ? Direction.TOP : Direction.BOTTOM;
            case HORIZONTAL -> invertedDir == Direction.LEFT ? Direction.RIGHT : Direction.LEFT;
            case TOP_LEFT -> invertedDir == Direction.RIGHT ? Direction.BOTTOM : Direction.RIGHT;
            case TOP_RIGHT -> invertedDir == Direction.LEFT ? Direction.BOTTOM : Direction.LEFT;
            case BOT_LEFT -> invertedDir == Direction.RIGHT ? Direction.TOP : Direction.RIGHT;
            case BOT_RIGHT -> invertedDir == Direction.LEFT ? Direction.TOP : Direction.LEFT;
            default -> throw new IllegalArgumentException();
        };
    }

    private static char updateTraceWith2Connections(List<Direction> connections) {
        if (contains(connections, Direction.TOP) && contains(connections, Direction.BOTTOM)) {
            return VERTICAL;
        } else if (contains(connections, Direction.LEFT) && contains(connections, Direction.RIGHT)) {
            return HORIZONTAL;
        } else if (contains(connections, Direction.TOP) && contains(connections, Direction.LEFT)) {
            return BOT_RIGHT;
        } else if (contains(connections, Direction.TOP) && contains(connections, Direction.RIGHT)) {
            return BOT_LEFT;
        } else if (contains(connections, Direction.BOTTOM) && contains(connections, Direction.LEFT)) {
            return TOP_RIGHT;
        } else if (contains(connections, Direction.BOTTOM) && contains(connections, Direction.RIGHT)) {
            return TOP_LEFT;
        }

        throw new IllegalStateException();
    }

    private static char updateTraceWith2Obstructions(List<Direction> obstructions) {
        if (contains(obstructions, Direction.TOP) && contains(obstructions, Direction.BOTTOM)) {
            return HORIZONTAL;
        } else if (contains(obstructions, Direction.LEFT) && contains(obstructions, Direction.RIGHT)) {
            return VERTICAL;
        } else if (contains(obstructions, Direction.TOP) && contains(obstructions, Direction.LEFT)) {
            return TOP_LEFT;
        } else if (contains(obstructions, Direction.TOP) && contains(obstructions, Direction.RIGHT)) {
            return TOP_RIGHT;
        } else if (contains(obstructions, Direction.BOTTOM) && contains(obstructions, Direction.LEFT)) {
            return BOT_LEFT;
        } else if (contains(obstructions, Direction.BOTTOM) && contains(obstructions, Direction.RIGHT)) {
            return BOT_RIGHT;
        }

        throw new IllegalStateException();
    }

    private static Coords2D getAdjacentPos(int row, int col, Direction direction) {
        return switch(direction) {
            case TOP -> new Coords2D(row - 1, col);
            case BOTTOM -> new Coords2D(row + 1, col);
            case LEFT -> new Coords2D(row, col - 1);
            case RIGHT -> new Coords2D(row, col + 1);
        };
    }


    private static <T> boolean contains(List<T> list, T elem) {
        for (T e : list) {
            if (e.equals(elem)) {
                return true;
            }
        }

        return false;
    }

    private static void updateTotalStates(PositionState state, Direction direction, List<Direction> connections,
                                          List<Direction> obstructions, List<Direction> damaged) {
        switch (state) {
            case CONNECTION -> connections.add(direction);
            case OBSTRUCTION -> obstructions.add(direction);
            case DAMAGED -> damaged.add(direction);
        }
    }

    /**
     * @return 1 if there can be a connection, -1 if there is an obstruction or edge, 0 if damaged
     */
    private static PositionState getPositionState(int row, int col, int rowDelta, int colDelta) {
        int deltaTraceRow = row + rowDelta;
        int deltaTraceCol = col + colDelta;

        if (deltaTraceRow < 0 || deltaTraceRow >= ROWS || deltaTraceCol < 0 || deltaTraceCol >= COLS) {
            return PositionState.OBSTRUCTION;
        }

        char deltaTrace = mainboard[row + rowDelta][col + colDelta];

        if (deltaTrace == DAMAGED) {
            return PositionState.DAMAGED;
        }

        if (deltaTrace == OBSTRUCTION) {
            return PositionState.OBSTRUCTION;
        }

        // if there is connection between trace and deltaTrace
        if ((rowDelta == -1 && (deltaTrace == VERTICAL || deltaTrace == TOP_LEFT || deltaTrace == TOP_RIGHT)) || // deltaTrace at the top
                (rowDelta == 1 && (deltaTrace == VERTICAL || deltaTrace == BOT_LEFT || deltaTrace == BOT_RIGHT)) || // deltaTrace at the bottom
                (colDelta == -1 && (deltaTrace == HORIZONTAL || deltaTrace == TOP_LEFT || deltaTrace == BOT_LEFT)) || // deltaTrace at the left
                (colDelta == 1 && (deltaTrace == HORIZONTAL || deltaTrace == TOP_RIGHT || deltaTrace == BOT_RIGHT))) { // deltaTrace at the right
            return PositionState.CONNECTION;
        }

        return PositionState.OBSTRUCTION;
    }

    private static long calculateTotalPrintTime() {
        long time = 0;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                char trace = mainboard[row][col];
                if (trace != DAMAGED && trace != OBSTRUCTION) {
                    time += (long) getBasePrintTime(trace) * calculatePositionFactor(row, col);
                }
            }
        }

        return time;
    }

    private static int getBasePrintTime(char trace) {
        return switch (trace) {
            case VERTICAL -> 2;
            case HORIZONTAL -> 3;
            case TOP_LEFT -> 5;
            case TOP_RIGHT -> 7;
            case BOT_LEFT -> 11;
            case BOT_RIGHT -> 13;
            default -> throw new IllegalArgumentException();
        };
    }

    private static int calculatePositionFactor(int row, int col) {
        return 1 + row + col * 1000;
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
