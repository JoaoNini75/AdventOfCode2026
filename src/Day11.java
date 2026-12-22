import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.function.Supplier;

public class Day11 {

    private static class Interval {
        public long min, max;

        public Interval(long min, long max) {
            this.min = min;
            this.max = max;
        }
    }

    enum InstructionType {
        SUM, SUB
    }

    enum ConditionalType {
        LESS, MORE, NONE
    }

    record Instruction(InstructionType type, long arg, ConditionalType condition, Long condArg) {}

    private static final List<Instruction> instructions = new ArrayList<>();

    void main() {
        readFile();

        long result1 = timeExecution(Day11::solve1);
        System.out.println("Part 1 solution: " + result1);

        long result2 = timeExecution(Day11::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static long solve1() {
        long acc = 2026L;

        for (Instruction instruction : instructions) {
            switch (instruction.condition) {
                case NONE:
                    acc = executeInstruction(acc, instruction);
                    break;

                case LESS:
                    if (acc < instruction.condArg) {
                        acc = executeInstruction(acc, instruction);
                    }
                    break;

                case MORE:
                    if (acc > instruction.condArg) {
                        acc = executeInstruction(acc, instruction);
                    }
                    break;
            }
        }

        return acc;
    }

    private static long executeInstruction(long acc, Instruction instruction) {
        return switch (instruction.type) {
            case SUM -> acc + instruction.arg;
            case SUB -> instruction.arg - acc;
        };
    }

    private static long solve2() {
        List<Interval> intervals = new ArrayList<>();
        intervals.add(new Interval(2026L, 2026L));
        System.out.println("total instructions: " + instructions.size());

        for (int i = instructions.size() - 1; i >= 0; i--) {
            System.out.println("curr instruction: " + i);
            System.out.println("intervals size: " + intervals.size());
            Instruction instruction = instructions.get(i);
            intervals = executeReversedInstruction(intervals, instruction);
            mergeIntervals(intervals);
        }

        return countTotalLocationIDs(intervals);
    }

    private static List<Interval> executeReversedInstruction(List<Interval> intervals, Instruction instruction) {
        List<Interval> newIntervals = new ArrayList<>();

        for (Interval interval : intervals) {
            switch (instruction.condition) {
                case NONE:
                    newIntervals.add(executeReversedInstructionCore(interval, instruction));
                    break;

                case LESS, MORE:
                    newIntervals.addAll(executeConditionalReversedInstruction(interval, instruction));
                    break;
            }
        }

        return newIntervals;
    }

    /*
        2 scenarios: execution and skipped
     */
    private static List<Interval> executeConditionalReversedInstruction(Interval interval, Instruction instruction) {
        List<Interval> newIntervals = new ArrayList<>();

        // execution scenario
        Interval executionInterval = executeReversedInstructionCore(interval, instruction);

        if (instruction.condition == ConditionalType.LESS) {
            executionInterval = intersectIntervalLt(executionInterval, instruction.condArg);
        } else {
            executionInterval = intersectIntervalGt(executionInterval, instruction.condArg);
        }

        if (executionInterval != null) {
            newIntervals.add(executionInterval);
        }

        // skipped scenario
        Interval skippedInterval = new Interval(interval.min, interval.max);

        if (instruction.condition == ConditionalType.LESS) {
            skippedInterval = intersectIntervalGtEq(skippedInterval, instruction.condArg);
        } else {
            skippedInterval = intersectIntervalLtEq(skippedInterval, instruction.condArg);
        }

        if (skippedInterval != null) {
            newIntervals.add(skippedInterval);
        }

        return newIntervals;
    }

    private static Interval intersectIntervalLt(Interval interval, Long condArg) {
        if (condArg <= interval.min) {
            return null;
        }

        if (condArg > interval.max) {
            return interval;
        }

        return new Interval(interval.min, condArg - 1);
    }

    private static Interval intersectIntervalLtEq(Interval interval, Long condArg) {
        if (condArg < interval.min) {
            return null;
        }

        if (condArg >= interval.max) {
            return interval;
        }

        return new Interval(interval.min, condArg);
    }

    private static Interval intersectIntervalGt(Interval interval, Long condArg) {
        if (condArg >= interval.max) {
            return null;
        }

        if (condArg < interval.min) {
            return interval;
        }

        return new Interval(condArg + 1, interval.max);
    }

    private static Interval intersectIntervalGtEq(Interval interval, Long condArg) {
        if (condArg > interval.max) {
            return null;
        }

        if (condArg <= interval.min) {
            return interval;
        }

        return new Interval(condArg, interval.max);
    }

    private static Interval executeReversedInstructionCore(Interval interval, Instruction instruction) {
        long newMin = 0L;
        long newMax = 0L;

        switch (instruction.type) {
            case SUM:
                newMin = interval.min - instruction.arg;
                newMax = interval.max - instruction.arg;
                break;

            case SUB:
                newMin = instruction.arg - interval.max;
                newMax = instruction.arg - interval.min;
                break;
        }

        return new Interval(newMin, newMax);
    }

    private static void mergeIntervals(List<Interval> intervals) {
        intervals.sort(Comparator.comparingLong(i -> i.min));

        for (int i = 0; i < intervals.size() - 1; ) {
            Interval current = intervals.get(i);
            Interval next = intervals.get(i + 1);

            if (current.max == Long.MAX_VALUE || next.min <= current.max + 1) {
                current.max = Math.max(current.max, next.max);
                intervals.remove(i + 1);
            } else {
                i++;
            }
        }
    }

    private static long countTotalLocationIDs(List<Interval> intervals) {
        long result = 0L;

        for (Interval interval : intervals) {
            result += interval.max - interval.min + 1;
        }

        return result;
    }

    private static void treatInput(String line) {
        Instruction instruction;

        if (!line.contains("if")) {
            if (line.contains("= acc")) {
                long arg = Long.parseLong(line.split("acc \\+ ")[1]);
                instruction = new Instruction(InstructionType.SUM, arg, ConditionalType.NONE, null);
            } else {
                long arg = Long.parseLong(line.split("= ")[1].split(" -")[0]);
                instruction = new Instruction(InstructionType.SUB, arg, ConditionalType.NONE, null);
            }

        } else {
            if (line.contains("= acc")) {
                if (line.contains("<")) {
                    long arg = Long.parseLong(line.split("acc \\+ ")[1].split(" if")[0]);
                    long condArg = Long.parseLong(line.split("< ")[1]);
                    instruction = new Instruction(InstructionType.SUM, arg, ConditionalType.LESS, condArg);
                } else {
                    long arg = Long.parseLong(line.split("acc \\+ ")[1].split(" if")[0]);
                    long condArg = Long.parseLong(line.split("> ")[1]);
                    instruction = new Instruction(InstructionType.SUM, arg, ConditionalType.MORE, condArg);
                }

            } else {
                if (line.contains("<")) {
                    long arg = Long.parseLong(line.split("= ")[1].split(" -")[0]);
                    long condArg = Long.parseLong(line.split("< ")[1]);
                    instruction = new Instruction(InstructionType.SUB, arg, ConditionalType.LESS, condArg);
                } else {
                    long arg = Long.parseLong(line.split("= ")[1].split(" -")[0]);
                    long condArg = Long.parseLong(line.split("> ")[1]);
                    instruction = new Instruction(InstructionType.SUB, arg, ConditionalType.MORE, condArg);
                }
            }
        }

        instructions.add(instruction);
    }

    private static void readFile() {
        String filename = Day11.class.getCanonicalName().toLowerCase() + ".txt";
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
