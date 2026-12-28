package day25;

import utils.MyUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Day25 {


    private static final int WIDTH = 5;
    private static final List<char[][]> KEY_LIST = new ArrayList<>();
    private static final List<char[][]> LOCK_LIST = new ArrayList<>();


    private static void prepareData(final List<String> inputLines) {
        List<char[]> current = new ArrayList<>();
        for (String line : inputLines) {
            if (line.isBlank()) {
                int size = current.size();
                char[][] schematic = new char[size][];
                for (int i = 0; i < size; i++) {
                    schematic[i] = current.get(i);
                }
                if (schematic[0][0] == '#') {
                    LOCK_LIST.add(schematic);
                } else {
                    KEY_LIST.add(schematic);
                }
                current = new ArrayList<>();
                continue;
            }
            current.add(line.strip().toCharArray());
        }
    }

    private static boolean checkIfOverlap(char[][] key, char[][] lock) {
        int lockHeight = lock.length;
        for (int i = 0; i < WIDTH; i++) {
            int keyCount = countInColumn(key, i);
            int lockCount = countInColumn(lock, i);
            if (keyCount + lockCount > lockHeight) return true;
        }
        return false;
    }

    private static int countInColumn(char[][] currentSchematic, int i) {
        return Math.toIntExact(Arrays.stream(currentSchematic)
                .map(row -> row[i])
                .filter(c -> c == '#')
                .count());
    }


    public static void partOne() {
        int counter = 0;
        for (int i = 0; i < LOCK_LIST.size(); i++) {
            char[][] currentLock = LOCK_LIST.get(i);
            for (int j = 0; j < KEY_LIST.size(); j++) {
                char[][] currentKey = KEY_LIST.get(j);
                if (!checkIfOverlap(currentKey, currentLock)) counter++;
            }
        }
        System.out.println("PartOne: counter = " + counter);
    }

    public static void partTwo() {

    }


    public static void main(String[] args) throws IOException {
        String pathToInputFile = "src/main/resources/2024.day25/input.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}
