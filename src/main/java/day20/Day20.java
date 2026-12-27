package day20;

import utils.MyUtils;

import java.io.IOException;
import java.util.*;

public class Day20 {

    //    private static final int DIFFERENCE = 100;
    private static final int DIFFERENCE = 2;
    private static final int CHEAT_VALUE = 20;
    private static final char START = 'S';
    private static final char END = 'E';
    private static final char WAll = '#';
    private static final char TRACE = '.';
    private static final int[][] DIRS = new int[][]{
            {-1, 0}, {1, 0}, {0, -1}, {0, +1}
    }; // up, dpwn, left, right

    private static int ROWS;
    private static int COLS;
    private static int START_VERTEX;
    private static int END_VERTEX;
    private static char[][] BOARD;
    private static Set<Integer>[] ADJACENCY_LISTS;


    private static void prepareData(final List<String> inputLines) {
        ROWS = inputLines.size();
        COLS = inputLines.getFirst().length();
        BOARD = new char[ROWS][];
        for (int i = 0; i < inputLines.size(); i++) {
            String currentLine = inputLines.get(i).strip();
            BOARD[i] = currentLine.toCharArray();
            if (currentLine.contains(String.valueOf(START))) {
                START_VERTEX = i * COLS + currentLine.indexOf(START);
            }
            if (currentLine.contains(String.valueOf(END))) {
                END_VERTEX = i * COLS + currentLine.indexOf(END);
            }
        }

        int vertices = ROWS * COLS;
        ADJACENCY_LISTS = new Set[vertices];
        for (int i = 0; i < vertices; i++) {
            ADJACENCY_LISTS[i] = new HashSet<>();
        }

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (BOARD[row][col] == WAll) continue;

                int currentVertex = row * COLS + col;
                for (int[] dir : DIRS) {
                    int newRow = row + dir[0];
                    int newCol = col + dir[1];
                    if (BOARD[newRow][newCol] == WAll) continue;

                    int neighbourVertex = newRow * COLS + newCol;
                    ADJACENCY_LISTS[currentVertex].add(neighbourVertex);
                    ADJACENCY_LISTS[neighbourVertex].add(currentVertex);
                }
            }
        }

    }

    private static int findShortestPathFromTo(int start, int end) {
        Map<Integer, Integer> pathsMap = new HashMap<>();
        Set<Integer> visited = new HashSet<>();
        PriorityQueue<int[]> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(dist -> dist[1]));

        pathsMap.put(start, 0);
        priorityQueue.add(new int[]{start, 0});
        while (!priorityQueue.isEmpty()) {
            int[] current = priorityQueue.poll();
            int currentVertex = current[0];
            int currentDist = current[1];
            visited.add(currentVertex);
            int newDist = currentDist + 1;
            for (int neighbour : ADJACENCY_LISTS[currentVertex]) {
                pathsMap.merge(neighbour, newDist, Math::min);
                if (!visited.contains(neighbour)) {
                    priorityQueue.add(new int[]{neighbour, newDist});
                }
            }
        }
        return pathsMap.getOrDefault(end, Integer.MAX_VALUE);
    }


    private static void rollbackVertexAsTrace(int row, int col) {
        int vertex = row * COLS + col;
        for (int[] dir : DIRS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            int neighbourVertex = newRow * COLS + newCol;
            ADJACENCY_LISTS[vertex] = new HashSet<>();
            ADJACENCY_LISTS[neighbourVertex].remove(vertex);
        }
    }

    private static void setVertexAsTrace(int row, int col) {
        int vertex = row * COLS + col;
        for (int[] dir : DIRS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            if (newRow <= 0 || newRow >= ROWS - 1 || newCol <= 0 || newCol >= COLS - 1) continue;
            if (BOARD[newRow][newCol] == WAll) continue;

            int neighbourVertex = newRow * COLS + newCol;
            ADJACENCY_LISTS[vertex].add(neighbourVertex);
            ADJACENCY_LISTS[neighbourVertex].add(vertex);
        }
    }

    private static int getWallsAround(int row, int col) {
        int counter = 0;
        for (int[] dir : DIRS) {
            if (BOARD[row + dir[0]][col + dir[1]] == WAll) counter++;
        }
        return counter;
    }

    public static void partOne() {
        int normalPath = findShortestPathFromTo(START_VERTEX, END_VERTEX);
        System.out.println("normalPath = " + normalPath);
        List<Integer> pathsList = new ArrayList<>();
        // tODO: faster?
        for (int row = 1; row < ROWS - 1; row++) {
            for (int col = 1; col < COLS - 1; col++) {
                if (BOARD[row][col] == WAll) {
                    int wallsAround = getWallsAround(row, col);
                    if (wallsAround > 2) continue;

                    setVertexAsTrace(row, col);
                    int path = findShortestPathFromTo(START_VERTEX, END_VERTEX);
                    if (normalPath - path >= DIFFERENCE) pathsList.add(path);
                    rollbackVertexAsTrace(row, col);
                }
            }
        }
        System.out.println("PartOne: result = " + pathsList.size());
    }


    private static List<Integer> setVerticesAsTraces(int row, int col, int cheatValue) {
        List<Integer> changed = new ArrayList<>();
        for (int i = row - cheatValue; i <= row + cheatValue; i++) {
            for (int j = col - cheatValue; j <= col + cheatValue; j++) {
                if (i <= 0 || i >= ROWS - 1 || j <= 0 || j >= COLS - 1) continue;
                if (Math.abs(row - i) + Math.abs(col - j) > cheatValue) continue;

                setVertexAsTrace(i, j);
                changed.add(i * COLS + j);
            }
        }
        return changed;
    }

    public static void partTwo() {
        int normalPath = findShortestPathFromTo(START_VERTEX, END_VERTEX);
        List<Integer> pathsList = new ArrayList<>();


        System.out.println("PartTwo: result = " + pathsList.size());
    }


    public static void main(String[] args) throws IOException {
        String pathToInputFile = "src/main/resources/2024.day20/input.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}
