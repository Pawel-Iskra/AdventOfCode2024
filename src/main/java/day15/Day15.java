package day15;

import utils.MyUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Day15 {

    private static final char UP = '^';
    private static final char DOWN = 'v';
    private static final char LEFT = '<';
    private static final char RIGHT = '>';
    private static final char WALL = '#';
    private static final char BOX = 'O';
    private static final char ROBOT = '@';
    private static final char FLOOR = '.';
    private static final int TO_TOP_EDGE_MULT = 100;

    private static char[][] BOARD;
    private static final List<Character> MOVES_LIST = new ArrayList<>();

    private static Position ROBOT_POSITION;
    private static int ROWS;
    private static int COLS;

    private record Position(int row, int col) {
    }

    private static int getGpsCoordValue(int row, int col) {
        return row * TO_TOP_EDGE_MULT + col;
    }

    private static int[] getMoveValues(char moveDir) {
        return switch (moveDir) {
            case UP -> new int[]{-1, 0}; // up
            case DOWN -> new int[]{1, 0}; // down
            case LEFT -> new int[]{0, -1}; // left
            case RIGHT -> new int[]{0, 1}; // right
            default -> throw new IllegalArgumentException("Not known move: " + moveDir);
        };
    }

    private static void printBoard() {
        System.out.println("Current board:");
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                System.out.print(BOARD[i][j] + " ");
            }
            System.out.println();
        }
    }

    private static void prepareData(final List<String> inputLines) {
        List<String> board = new ArrayList<>();
        for (String line : inputLines) {

            if (line.isBlank()) {
                ROWS = board.size();
                COLS = board.getFirst().length();
                BOARD = new char[ROWS][COLS];
                for (int i = 0; i < board.size(); i++) {
                    BOARD[i] = board.get(i).toCharArray();
                }
                continue;
            }

            if (line.contains(String.valueOf(WALL))) {
                board.add(line);
                if (line.contains(String.valueOf(ROBOT))) {
                    ROBOT_POSITION = new Position(board.size() - 1, line.indexOf(ROBOT));
                }
            } else {
                MOVES_LIST.addAll(line.chars().mapToObj(c -> (char) c).toList());
            }
        }
        System.out.println("MOVES_LIST = " + MOVES_LIST);
        System.out.println("ROBOT_POSITION = " + ROBOT_POSITION);
//        printBoard();
    }


    public static void partOne() {
        int sum = 0;

        for (char moveDir : MOVES_LIST) {
            int roboRow = ROBOT_POSITION.row();
            int roboCol = ROBOT_POSITION.col();

            int[] move = getMoveValues(moveDir);
            int newRow = roboRow + move[0];
            int newCol = roboCol + move[1];

            char destinationSymbol = BOARD[newRow][newCol];
            if (destinationSymbol == WALL) {
                continue;
            } else {
                if (destinationSymbol == BOX) {
                    boolean pushed = pushBoxIfPossible(roboRow, roboCol, move, moveDir);
                    if (pushed) {
                        ROBOT_POSITION = new Position(newRow, newCol);
                        BOARD[roboRow][roboCol] = FLOOR;
                    }
                } else {
                    ROBOT_POSITION = new Position(newRow, newCol);
                    BOARD[newRow][newCol] = ROBOT;
                    BOARD[roboRow][roboCol] = FLOOR;
                }
            }
//            printBoard();
        }

        sum = calculateGpsCoordinateValue();
        System.out.println("sum = " + sum);
    }

    private static int calculateGpsCoordinateValue() {
        int sum = 0;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if(BOARD[i][j] == BOX) {
                    sum += getGpsCoordValue(i, j);
                }
            }
        }
        return sum;
    }

    private static boolean pushBoxIfPossible(int roboRow, int roboCol, int[] move, char moveDir) {
        int nextRow = roboRow + move[0] * 2;
        int nextCol = roboCol + move[1] * 2;
        while (true) {

            if (BOARD[nextRow][nextCol] == WALL) {
                break;
            }

            if (BOARD[nextRow][nextCol] == FLOOR) {
                for (int i = 0; i < (Math.abs(nextRow - roboRow) + Math.abs(nextCol - roboCol)); i++) {
                    BOARD[nextRow - move[0] * i][nextCol - move[1] * i]
                            = BOARD[nextRow - move[0] * (i + 1)][nextCol - move[1] * (i + 1)];
                }
                return true;
            }

            nextRow = nextRow + move[0];
            nextCol = nextCol + move[1];
        }


        return false;
    }


    public static void partTwo() {

    }


    public static void main(String[] args) throws IOException {
        String pathToInputFile = "src/main/resources/2024.day15/input.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}
