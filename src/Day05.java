import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.function.Supplier;

public class Day05 {

    private final static String BKSP = "bksp";
    private final static String OCT = "oct";
    private final static String SUBST = "subst";
    private final static String DIV = "div";
    private final static String MULT = "mult";
    private final static String APPEND = "append";

    private record Button(String operation, Integer arg1, Integer arg2) {}

    private static final List<Button> buttons = new ArrayList<>();

    void main() {
        readFile();

        int result1 = timeExecution(Day05::solve1);
        System.out.println("Part 1 solution: " + result1);

        int result2 = timeExecution(Day05::solve2);
        System.out.println("Part 2 solution: " + result2);
    }

    private static int solve1() {
        Set<Integer> distinctNumbers = new HashSet<>();

        // press 1 button
        for (int idx = 0; idx < buttons.size(); idx++) {
            List<Integer> buttonIndexes = new ArrayList<>();
            buttonIndexes.add(idx);
            distinctNumbers.add(pressButtonSequence(buttonIndexes));
        }

        // press 2 buttons
        for (int idx1 = 0; idx1 < buttons.size(); idx1++) {
            for (int idx2 = 0; idx2 < buttons.size(); idx2++) {
                List<Integer> buttonIndexes = new ArrayList<>();
                buttonIndexes.add(idx1);
                buttonIndexes.add(idx2);
                distinctNumbers.add(pressButtonSequence(buttonIndexes));
            }
        }

        // press 3 buttons
        for (int idx1 = 0; idx1 < buttons.size(); idx1++) {
            for (int idx2 = 0; idx2 < buttons.size(); idx2++) {
                for (int idx3 = 0; idx3 < buttons.size(); idx3++) {
                    List<Integer> buttonIndexes = new ArrayList<>();
                    buttonIndexes.add(idx1);
                    buttonIndexes.add(idx2);
                    buttonIndexes.add(idx3);
                    distinctNumbers.add(pressButtonSequence(buttonIndexes));
                }
            }
        }

        return distinctNumbers.stream().reduce(0, Integer::sum);
    }

    private static int pressButtonSequence(List<Integer> buttonIndexes) {
        int display = 0;

        for (int buttonIndex : buttonIndexes) {
            Button currButton = buttons.get(buttonIndex);
            display = getNewDisplay(currButton, display);
        }

        return display;
    }

    private static int getNewDisplay(Button currButton, int display) {
        return switch (currButton.operation) {
            case BKSP -> display / 10;
            case OCT -> Integer.parseInt(Integer.toOctalString(display));
            case SUBST -> Integer.parseInt(String.valueOf(display).replace(
                    String.valueOf(currButton.arg1), String.valueOf(currButton.arg2)));
            case DIV -> display / currButton.arg1;
            case MULT -> display * currButton.arg1;
            case APPEND -> display * 10 + currButton.arg1;
            default -> throw new IllegalStateException("Unexpected value: " + currButton.operation);
        };
    }

    private static int getNewDisplay4DigitLimit(Button currButton, int display) {
        int newDisplay = getNewDisplay(currButton, display);
        return newDisplay <= 9999 ? newDisplay : display;
    }

    private static int solve2() {
        Set<Integer> distinctNumbers = new HashSet<>();
        Deque<Integer> numbersToExplore = new ArrayDeque<>();

        distinctNumbers.add(0);
        numbersToExplore.push(0);

        while (!numbersToExplore.isEmpty()) {
            int currNumber = numbersToExplore.pop();

            for (Button button : buttons) {
                int newNumber = getNewDisplay4DigitLimit(button, currNumber);

                if (distinctNumbers.add(newNumber)) {
                    numbersToExplore.push(newNumber);
                }
            }
        }

        return distinctNumbers.stream().reduce(0, Integer::sum);
    }

    private static void treatInput(String line) {
        String inputTrimmed = line.substring(1, line.length() - 1);
        String[] rawButtons = inputTrimmed.split("] \\[");

        for (String button : rawButtons) {
            if (button.equals(BKSP)) {
                buttons.add(new Button(BKSP, null, null));
            } else if (button.equals(OCT)) {
                buttons.add(new Button(OCT, null, null));
            } else if (button.contains("->")) {
                buttons.add(new Button(SUBST, Integer.parseInt(button.charAt(0) + ""), Integer.parseInt(button.charAt(3) + "")));
            } else if (button.contains("/")) {
                buttons.add(new Button(DIV, Integer.parseInt(button.substring(1)), null));
            } else if (button.contains("*")) {
                buttons.add(new Button(MULT, Integer.parseInt(button.substring(1)), null));
            } else {
                buttons.add(new Button(APPEND, Integer.parseInt(button), null));
            }
        }
    }

    private static void readFile() {
        String filename = Day05.class.getCanonicalName().toLowerCase() + ".txt";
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
