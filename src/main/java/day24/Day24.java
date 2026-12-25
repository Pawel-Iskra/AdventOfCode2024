package day24;

import utils.MyUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Day24 {

    private static final Map<String, Integer> ALL_VALUES = new HashMap<>();
    private static final Map<String, Connection> CONN_BY_RESULT = new HashMap<>();
    private static final List<Connection> CONNECTIONS = new ArrayList<>();


    private record Connection(String first, Gate gate, String second, String result) {
    }

    private enum Gate {
        OR, AND, XOR
    }

    private static void prepareData(final List<String> inputLines) {
        for (String line : inputLines) {
            if (line.contains(":")) {
                String[] lineParts = line.split(":");
                String name = lineParts[0];
                int value = Integer.parseInt(lineParts[1].strip());
                ALL_VALUES.put(name, value);
            }

            if (line.contains("->")) {
                String[] lineParts = line.split(" ");
                Connection connection = new Connection(lineParts[0], Gate.valueOf(lineParts[1].toUpperCase()), lineParts[2], lineParts[4]);
                CONNECTIONS.add(connection);
                CONN_BY_RESULT.put(lineParts[4], connection);
            }
        }
//        System.out.println("CONNECTIONS = " + CONNECTIONS);
//        System.out.println("START_VALUES = " + START_VALUES);
    }


    public static void partOne() {
        while (true) {
            boolean anyInstructionsPerformed = performInstructions();
            if (!anyInstructionsPerformed) break;
        }

        List<Integer> zValues = ALL_VALUES
                .entrySet()
                .stream()
                .filter(entry -> entry.getKey().contains("z"))
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .toList()
                .reversed();
//        System.out.println("zValues = " + zValues);
        String zBinary = zValues.stream().map(String::valueOf).collect(Collectors.joining());
//        System.out.println("zBinary = " + zBinary);
        long intValue = Long.parseLong(zBinary, 2);
        System.out.println("Part I: value = " + intValue);
    }

    private static boolean performInstructions() {
        int sizeBefore = ALL_VALUES.size();
//        System.out.println("sizeBefore = " + sizeBefore);
        CONNECTIONS.forEach(connection -> {
            String first = connection.first();
            String second = connection.second();
            if (ALL_VALUES.containsKey(first) && ALL_VALUES.containsKey(second)) {
                int result = performOneGateInstruction(first, second, connection.gate());
                ALL_VALUES.put(connection.result(), result);
            }
        });
        return ALL_VALUES.size() > sizeBefore;
    }

    private static int performOneGateInstruction(String first, String second, Gate gate) {
        int firstInt = ALL_VALUES.get(first);
        int secondInt = ALL_VALUES.get(second);
        return switch (gate) {
            case OR -> (firstInt == 1 || secondInt == 1) ? 1 : 0;
            case AND -> (firstInt == 1 && secondInt == 1) ? 1 : 0;
            case XOR -> (firstInt != secondInt) ? 1 : 0;
        };
    }


    public static void partTwo() {

    }

    private static Connection findConnection(String first, Gate gate, String second) {
        return CONNECTIONS.stream()
                .filter(conn -> conn.gate() == gate)
                .filter(conn ->
                        (conn.first().equals(first) && conn.second().equals(second)) ||
                                (conn.first().equals(second) && conn.second().equals(first))
                )
                .findFirst()
                .orElse(null);
    }


    // Z3 Solver

    public static void main(String[] args) throws IOException {
        String pathToInputFile = "src/main/resources/2024.day24/input.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}
