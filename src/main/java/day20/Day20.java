package day20;

import utils.MyUtils;

import java.io.IOException;
import java.util.*;

public class Day20 {

    private static final int CHEAT_VALUE_PART_ONE = 2;
    private static final int CHEAT_VALUE_PART_TWO = 20;
    private static final int DIFFERENCE_TO_SAVE = 100;
    private static final char START = 'S';
    private static final char END = 'E';
    private static final char WAll = '#';
    private static final char TRACE = '.';
    private static final int[][] DIRS = new int[][]{
            {-1, 0}, {1, 0}, {0, -1}, {0, +1}
    };    //   up,    down,   left,    right

    private static int ROWS;
    private static int COLS;
    private static int START_VERTEX;
    private static int END_VERTEX;
    private static char[][] BOARD;
    private static Set<Integer>[] ADJACENCY_LISTS;
    private static int[] DISTANCES_FROM_START;
    private static int[] DISTANCES_FROM_END;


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
        DISTANCES_FROM_START = bfs(START_VERTEX);
        DISTANCES_FROM_END = bfs(END_VERTEX);
    }

    private static int findShortestPathFromTo(int start, int end) {
        Map<Integer, Integer> pathsMap = new HashMap<>();
        Queue<Integer> queue = new ArrayDeque<>();
        pathsMap.put(start, 0);
        queue.add(start);
        while (!queue.isEmpty()) {
            int currentVertex = queue.poll();
            int currentDistance = pathsMap.get(currentVertex);
            for (int neighbour : ADJACENCY_LISTS[currentVertex]) {
                if (pathsMap.putIfAbsent(neighbour, currentDistance + 1) == null) {
                    queue.add(neighbour);
                }
            }
        }
        return pathsMap.getOrDefault(end, Integer.MAX_VALUE);
    }


    private static void rollbackVertexFromTraceToWall(int row, int col) {
        int vertex = row * COLS + col;
        ADJACENCY_LISTS[vertex] = new HashSet<>();
        for (int[] dir : DIRS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            int neighbourVertex = newRow * COLS + newCol;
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


    public static void partOneWorksButSlow() {
        long start = System.currentTimeMillis();
        int normalPath = findShortestPathFromTo(START_VERTEX, END_VERTEX);
        List<Integer> pathsList = new ArrayList<>();
        for (int row = 1; row < ROWS - 1; row++) {
            for (int col = 1; col < COLS - 1; col++) {
                if (BOARD[row][col] == WAll) {
                    int wallsAround = getWallsAround(row, col);
                    if (wallsAround > 2) continue;

                    setVertexAsTrace(row, col);
                    int path = findShortestPathFromTo(START_VERTEX, END_VERTEX);
                    if (normalPath - path >= DIFFERENCE_TO_SAVE) pathsList.add(path);
                    rollbackVertexFromTraceToWall(row, col);
                }
            }
        }
        long end = System.currentTimeMillis();
        System.out.println("PartOne: result = " + pathsList.size());
        System.out.println("time = " + (end - start) / 1000 + "," + (end - start) % 1000 + "s");
        /*
        1. PriorityQueue<int[]>, Set<Integer> visited ==> time = 8,813s
        2. ArrayDeque, no Set, pathsMap.putIfAbsent()==null-> queue.add() ==> time = 5,874s
     */
    }



    private static int[] bfs(int startVertex) {
        int[] distancesFromStart = new int[ROWS * COLS];
        Arrays.fill(distancesFromStart, Integer.MAX_VALUE);
        distancesFromStart[startVertex] = 0;

        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(startVertex);
        while (!queue.isEmpty()) {
            int currentVertex = queue.poll();
            int currentDistance = distancesFromStart[currentVertex];
            for (int neighbour : ADJACENCY_LISTS[currentVertex]) {
                if (distancesFromStart[neighbour] == Integer.MAX_VALUE) {
                    distancesFromStart[neighbour] = currentDistance + 1;
                    queue.add(neighbour);
                }
            }
        }
        return distancesFromStart;
    }

    private static int findShorterPathsFromStartToEndWithCheating(int cheatValue){
        int counter = 0;
        int normalPath = DISTANCES_FROM_START[END_VERTEX];
        int vertices = ROWS * COLS;
        for (int start = 0; start < vertices; start++) {
            if (DISTANCES_FROM_START[start] == Integer.MAX_VALUE) continue;

            int startRow = start / COLS;
            int startCol = start % COLS;

            for (int end = 0; end < vertices; end++) {
                if (DISTANCES_FROM_END[end] == Integer.MAX_VALUE) continue;

                int endRow = end / COLS;
                int endCol = end % COLS;

                int cheatDist = Math.abs(startRow - endRow) + Math.abs(startCol - endCol);
                if (cheatDist > cheatValue) continue;

                int path = DISTANCES_FROM_START[start] + cheatDist + DISTANCES_FROM_END[end];
                if (normalPath - path >= DIFFERENCE_TO_SAVE) counter++;
            }
        }
        return counter;
    }

    private static void partOne() {
        int count = findShorterPathsFromStartToEndWithCheating(CHEAT_VALUE_PART_ONE);
        System.out.println("PartTwo: result = " + count);
    }

    public static void partTwo() {
        int count = findShorterPathsFromStartToEndWithCheating(CHEAT_VALUE_PART_TWO);
        System.out.println("PartTwo: result = " + count);
    }


    public static void main(String[] args) throws IOException {
        String pathToInputFile = "src/main/resources/2024.day20/input.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}
