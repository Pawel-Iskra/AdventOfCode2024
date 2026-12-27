package day15;

import utils.MyUtils;

import java.io.IOException;
import java.util.*;

public class Day15 {

    private static final char UP = '^';
    private static final char DOWN = 'v';
    private static final char LEFT = '<';
    private static final char RIGHT = '>';
    private static final char WALL = '#';
    private static final char BOX = 'O';
    private static final char ROBOT = '@';
    private static final char FLOOR = '.';
    private static final String WALL_STR = "#";
    private static final String BOX_STR = "O";
    private static final String ROBOT_STR = "@";
    private static final String FLOOR_STR = ".";
    private static final int TO_TOP_EDGE_MULT = 100;
    private static final Map<String, String> RESIZING_MAP = Map.of(
            WALL_STR, "##",
            BOX_STR, "[]",
            FLOOR_STR, "..",
            ROBOT_STR, "@."
    );

    private static char[][] BOARD;
    private static char[][] BOARD_PART_TWO;
    private static final List<Character> MOVES_LIST = new ArrayList<>();

    private static int ROWS;
    private static int COLS;
    private static int COLS_PART_TWO;
    private static Position ROBOT_POSITION;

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

    private static void printBoard(char[][] board) {
        System.out.println("Current board:");
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < board[i].length; j++) {
                System.out.print(board[i][j] + " ");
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
                BOARD_PART_TWO = new char[ROWS][];
                for (int i = 0; i < board.size(); i++) {
                    BOARD[i] = board.get(i).toCharArray();
                    BOARD_PART_TWO[i] = board.get(i)
                            .replaceAll(WALL_STR, RESIZING_MAP.get(WALL_STR))
                            .replaceAll(BOX_STR, RESIZING_MAP.get(BOX_STR))
                            .replaceAll("\\.", RESIZING_MAP.get(FLOOR_STR))
                            .replaceAll(ROBOT_STR, RESIZING_MAP.get(ROBOT_STR))
                            .toCharArray();
                }
                COLS_PART_TWO = BOARD_PART_TWO[0].length;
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
    }


    private static boolean pushBoxIfPossiblePartOne(int roboRow, int roboCol, int[] move) {
        int nextRow = roboRow + move[0] * 2;
        int nextCol = roboCol + move[1] * 2;

        while (BOARD[nextRow][nextCol] != WALL) {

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


    private static int calculateGpsCoordinateValue() {
        int sum = 0;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (BOARD[i][j] == BOX) {
                    sum += getGpsCoordValue(i, j);
                }
            }
        }
        return sum;
    }


    public static void partOne() {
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
                    boolean pushed = pushBoxIfPossiblePartOne(roboRow, roboCol, move);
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
        }
        int sum = calculateGpsCoordinateValue();
        System.out.println("PartOne: sum = " + sum);
    }

    // TODO: cleaning/refactor

    public static void partTwo() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS_PART_TWO; j++) {
                if (BOARD_PART_TWO[i][j] == ROBOT) {
                    ROBOT_POSITION = new Position(i, j);
                }
            }
        }

        for (char moveDir : MOVES_LIST) {
            int roboRow = ROBOT_POSITION.row();
            int roboCol = ROBOT_POSITION.col();

            int[] move = getMoveValues(moveDir);
            int newRow = roboRow + move[0];
            int newCol = roboCol + move[1];

            char destinationSymbol = BOARD_PART_TWO[newRow][newCol];
            if (destinationSymbol == WALL) {
                continue;
            } else if (destinationSymbol == FLOOR) {
                BOARD_PART_TWO[newRow][newCol] = ROBOT;
                BOARD_PART_TWO[roboRow][roboCol] = FLOOR;
                ROBOT_POSITION = new Position(newRow, newCol);
            } else {
                boolean isPushed = pushBoxIfPossiblePartTwo(roboRow, roboCol, move);
                if (isPushed) {
                    ROBOT_POSITION = new Position(newRow, newCol);
                    BOARD_PART_TWO[newRow][newCol] = ROBOT;
                    BOARD_PART_TWO[roboRow][roboCol] = FLOOR;
                }
            }
        }

        int sum = calculateGpsCoordinateValuePartTwo();
        System.out.println("PartTwo: sum = " + sum);
    }

    private static boolean pushBoxIfPossiblePartTwo(int roboRow, int roboCol, int[] move) {
        if (move[0] == 0) {
            return moveRightLeftPartTwo(roboRow, roboCol, move);
            // mechanics for move to left and right are the same as for partOne
        }

        List<Position> positionsToBePushed = findPositionsToBePushed(roboRow, roboCol, move);

        boolean canBePushed = isAnyWallOnWay(positionsToBePushed, move);

        if (canBePushed) {
            pushPositions(positionsToBePushed, move);
            return true;
        }
        return false;
    }

    private static void pushPositions(List<Position> positionsToBePushed, int[] move) {
        if (move[0] == -1) {
            positionsToBePushed = positionsToBePushed.stream()
                    .sorted(Comparator.comparingInt(Position::row))
                    .toList();
        } else {
            positionsToBePushed = positionsToBePushed.stream()
                    .sorted(Comparator.comparingInt(Position::row).reversed())
                    .toList();
        }
        for (int i = 0; i < positionsToBePushed.size(); i++) {
            Position position = positionsToBePushed.get(i);
            BOARD_PART_TWO[position.row() + move[0]][position.col()] = BOARD_PART_TWO[position.row()][position.col()];
            BOARD_PART_TWO[position.row()][position.col()] = FLOOR;
        }
    }

    private static List<Position> findPositionsToBePushed(int roboRow, int roboCol, int[] move) {
        int nextRow = roboRow + move[0];
        int nextCol = roboCol + move[1];
        List<Position> positionsToBePushed = new ArrayList<>();
        positionsToBePushed.add(new Position(nextRow, nextCol));
        if (BOARD_PART_TWO[nextRow][nextCol] == '[') positionsToBePushed.add(new Position(nextRow, nextCol + 1));
        if (BOARD_PART_TWO[nextRow][nextCol] == ']') positionsToBePushed.add(new Position(nextRow, nextCol - 1));
        int frontRow = nextRow;

        while (isAheadAnyBox(positionsToBePushed, move, frontRow)) {
            frontRow = frontRow + move[0];
        }
        return positionsToBePushed;
    }

    private static boolean isAnyWallOnWay(List<Position> positionsToBePushed, int[] move) {
        for (Position position : positionsToBePushed) {
            if (BOARD_PART_TWO[position.row() + move[0]][position.col] == WALL) return false;
        }
        return true;
    }

    private static boolean isAheadAnyBox(List<Position> positionsToBePushed, int[] move, int frontRow) {
        Set<Position> positionsToAdd = new HashSet<>();
        for (Position position : positionsToBePushed) {
            if (position.row() == frontRow) {
                int col = position.col();
                int nextRow = frontRow + move[0];
                if (BOARD_PART_TWO[nextRow][col] == '[') {
                    positionsToAdd.add(new Position(nextRow, col));
                    positionsToAdd.add(new Position(nextRow, col + 1));
                }
                if (BOARD_PART_TWO[nextRow][col] == ']') {
                    positionsToAdd.add(new Position(nextRow, col));
                    positionsToAdd.add(new Position(nextRow, col - 1));
                }
            }
        }
        positionsToBePushed.addAll(positionsToAdd);
        return !positionsToAdd.isEmpty();
    }


    // move to left and right are the same as for partOne
    private static boolean moveRightLeftPartTwo(int roboRow, int roboCol, int[] move) {
        int nextRow = roboRow + move[0] * 2;
        int nextCol = roboCol + move[1] * 2;

        while (BOARD_PART_TWO[nextRow][nextCol] != WALL) {

            if (BOARD_PART_TWO[nextRow][nextCol] == FLOOR) {
                for (int i = 0; i < (Math.abs(nextRow - roboRow) + Math.abs(nextCol - roboCol)); i++) {
                    BOARD_PART_TWO[nextRow - move[0] * i][nextCol - move[1] * i]
                            = BOARD_PART_TWO[nextRow - move[0] * (i + 1)][nextCol - move[1] * (i + 1)];
                }
                return true;
            }
            nextRow = nextRow + move[0];
            nextCol = nextCol + move[1];
        }
        return false;
    }


    private static int calculateGpsCoordinateValuePartTwo() {
        int sum = 0;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS_PART_TWO; j++) {
                if (BOARD_PART_TWO[i][j] == '[') {
                    sum += getGpsCoordValue(i, j);
                }
            }
        }
        return sum;
    }


    public static void main(String[] args) throws IOException {
        String pathToInputFile = "src/main/resources/2024.day15/input.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}
