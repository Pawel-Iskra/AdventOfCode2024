package day17;

import utils.MyUtils;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class Day17 {

    private static final List<Integer> OUT = new ArrayList<>();

    private static int REGISTER_A;
    private static int REGISTER_B;
    private static int REGISTER_C;
    private static int POINTER;
    private static int[] PROGRAM;

    private record State(int pointer, int registerA, int registerB, int registerC) {
    }


    private static void runInstruction(int opcode, int operand) {
        switch (opcode) {
            case 0 -> adv(operand);
            case 1 -> bxl(operand);
            case 2 -> bst(operand);
            case 3 -> jnz(operand);
            case 4 -> bxc(operand);
            case 5 -> out(operand);
            case 6 -> bdv(operand);
            case 7 -> cdv(operand);
            default -> throw new IllegalArgumentException("Invalid opcode");
        }
    }

    private static int getComboOperand(int comboOperand) {
        if (comboOperand <= 3) return comboOperand;
        if (comboOperand == 4) return REGISTER_A;
        if (comboOperand == 5) return REGISTER_B;
        if (comboOperand == 6) return REGISTER_C;
        return 7;
    }

    private static void adv(int comboOperand) {
        int operand = getComboOperand(comboOperand);
        REGISTER_A = REGISTER_A / Math.powExact(2, operand);
    }

    private static void bxl(int operand) {
        REGISTER_B = REGISTER_B ^ operand;
    }

    private static void bst(int comboOperand) {
        int operand = getComboOperand(comboOperand);
        REGISTER_B = operand % 8;
    }

    private static void jnz(int operand) {
        if (REGISTER_A == 0) return;
        POINTER = operand;
    }

    private static void bxc(int operand) {
        REGISTER_B = REGISTER_B ^ REGISTER_C;
    }

    private static void out(int comboOperand) {
        OUT.add(getComboOperand(comboOperand) % 8);
    }

    private static void bdv(int comboOperand) {
        int operand = getComboOperand(comboOperand);
        REGISTER_B = REGISTER_A / Math.powExact(2, operand);
    }

    private static void cdv(int comboOperand) {
        int operand = getComboOperand(comboOperand);
        REGISTER_C = REGISTER_A / Math.powExact(2, operand);
    }


    private static void prepareData(final List<String> inputLines) {
        for (String line : inputLines) {
            if (line.isBlank()) continue;

            if (line.contains("Register")) {
                int value = Integer.parseInt(line.replaceAll("[^0-9]", ""));
                if (line.contains("A:")) REGISTER_A = value;
                if (line.contains("B:")) REGISTER_B = value;
                if (line.contains("C:")) REGISTER_C = value;
            }
            if (line.contains("Program")) {
                String[] lineParts = line.split(" ");
                PROGRAM = Arrays.stream(lineParts[1].split(","))
                        .map(Integer::parseInt)
                        .mapToInt(Integer::intValue)
                        .toArray();
            }
        }
        POINTER = 0;
    }


    public static void partOne() {
        Set<State> visited = new HashSet<>();
        int programLength = PROGRAM.length;
        while (POINTER < programLength) {

            if (!visited.add(new State(POINTER, REGISTER_A, REGISTER_B, REGISTER_C))) {
                System.out.println("Infinite loop detected => break");
                break;
            }

            int opcode = PROGRAM[POINTER];
            runInstruction(opcode, PROGRAM[POINTER + 1]);
            if (opcode != 3) POINTER += 2;
        }
        String out = OUT.stream().map(String::valueOf).collect(Collectors.joining(","));
        System.out.println("PartOne: out = " + out);
    }


    public static void partTwo() {

    }


    public static void main(String[] args) throws IOException {
        String pathToInputFile = "src/main/resources/2024.day17/input.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}
