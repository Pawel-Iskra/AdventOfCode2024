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
    private static final char LEFT_BRACKET = '[';
    private static final char RIGHT_BRACKET = ']';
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

    private static char[][] BOARD_PART_ONE;
    private static char[][] BOARD_PART_TWO;
    private static final List<Character> MOVES_LIST = new ArrayList<>();

    private static int ROWS;
    private static int COLS;
    private static int COLS_PART_TWO;
    private static Position ROBOT_POSITION_PART_ONE;
    private static Position ROBOT_POSITION_PART_TWO;

    private record Position(int row, int col) {
    }

    private record MoveInBoard(int row, int col) {
    }


    private static void printBoard(char[][] board) {
        System.out.println("Current board:");
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                System.out.print(board[i][j] + " ");
            }
            System.out.println();
        }
    }

    private static MoveInBoard getMoveValues(char moveDir) {
        return switch (moveDir) {
            case UP -> new MoveInBoard(-1, 0); // up
            case DOWN -> new MoveInBoard(1, 0); // down
            case LEFT -> new MoveInBoard(0, -1); // left
            case RIGHT -> new MoveInBoard(0, 1); // right
            default -> throw new IllegalArgumentException("Not known move: " + moveDir);
        };
    }

    private static int getGpsCoordValue(int row, int col) {
        return row * TO_TOP_EDGE_MULT + col;
    }

    private static int calculateGpsCoordinateValuePartOne() {
        int sum = 0;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (BOARD_PART_ONE[i][j] == BOX) {
                    sum += getGpsCoordValue(i, j);
                }
            }
        }
        return sum;
    }

    private static boolean pushBoxIfPossible(int roboRow, int roboCol, MoveInBoard move, char[][] board) {
        int nextRow = roboRow + move.row() * 2;
        int nextCol = roboCol + move.col() * 2;

        while (board[nextRow][nextCol] != WALL) {

            if (board[nextRow][nextCol] == FLOOR) {
                for (int i = 0; i < (Math.abs(nextRow - roboRow) + Math.abs(nextCol - roboCol)); i++) {
                    board[nextRow - move.row() * i][nextCol - move.col() * i]
                            = board[nextRow - move.row() * (i + 1)][nextCol - move.col() * (i + 1)];
                }
                return true;
            }
            nextRow = nextRow + move.row();
            nextCol = nextCol + move.col();
        }
        return false;
    }

    private static boolean pushBoxIfPossiblePartTwo(int roboRow, int roboCol, MoveInBoard move) {
        if (move.row() == 0) {
            return pushBoxIfPossible(roboRow, roboCol, move, BOARD_PART_TWO);
        } // move to left and right are the same as for partOne

        List<Position> positionsToBePushed = findPositionsToBePushed(roboRow, roboCol, move);

        boolean canBePushed = isAnyWallOnWay(positionsToBePushed, move);
        if (canBePushed) {
            pushPositions(positionsToBePushed, move);
            return true;
        }
        return false;
    }

    private static void pushPositions(List<Position> positionsToBePushed, MoveInBoard move) {
        positionsToBePushed.sort(Comparator.comparingInt(Position::row));
        if (move.row() == 1) positionsToBePushed.sort(Comparator.comparingInt(Position::row).reversed());

        for (Position position : positionsToBePushed) {
            BOARD_PART_TWO[position.row() + move.row()][position.col()] = BOARD_PART_TWO[position.row()][position.col()];
            BOARD_PART_TWO[position.row()][position.col()] = FLOOR;
        }
    }

    private static List<Position> findPositionsToBePushed(int roboRow, int roboCol, MoveInBoard move) {
        int nextRow = roboRow + move.row();
        int nextCol = roboCol + move.col();
        List<Position> positionsToBePushed = new ArrayList<>();
        positionsToBePushed.add(new Position(nextRow, nextCol));
        if (BOARD_PART_TWO[nextRow][nextCol] == LEFT_BRACKET)
            positionsToBePushed.add(new Position(nextRow, nextCol + 1));
        if (BOARD_PART_TWO[nextRow][nextCol] == RIGHT_BRACKET)
            positionsToBePushed.add(new Position(nextRow, nextCol - 1));
        int frontRow = nextRow;

        while (isAheadAnyBox(positionsToBePushed, move, frontRow)) {
            frontRow = frontRow + move.row();
        }
        return positionsToBePushed;
    }

    private static boolean isAnyWallOnWay(List<Position> positionsToBePushed, MoveInBoard move) {
        for (Position position : positionsToBePushed) {
            if (BOARD_PART_TWO[position.row() + move.row()][position.col] == WALL) return false;
        }
        return true;
    }

    private static boolean isAheadAnyBox(List<Position> positionsToBePushed, MoveInBoard move, int frontRow) {
        Set<Position> positionsToAdd = new HashSet<>();
        for (Position position : positionsToBePushed) {
            if (position.row() == frontRow) {
                int col = position.col();
                int nextRow = frontRow + move.row();
                if (BOARD_PART_TWO[nextRow][col] == LEFT_BRACKET) {
                    positionsToAdd.add(new Position(nextRow, col));
                    positionsToAdd.add(new Position(nextRow, col + 1));
                }
                if (BOARD_PART_TWO[nextRow][col] == RIGHT_BRACKET) {
                    positionsToAdd.add(new Position(nextRow, col));
                    positionsToAdd.add(new Position(nextRow, col - 1));
                }
            }
        }
        positionsToBePushed.addAll(positionsToAdd);
        return !positionsToAdd.isEmpty();
    }

    private static int calculateGpsCoordinateValuePartTwo() {
        int sum = 0;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS_PART_TWO; j++) {
                if (BOARD_PART_TWO[i][j] == LEFT_BRACKET) {
                    sum += getGpsCoordValue(i, j);
                }
            }
        }
        return sum;
    }

    private static void prepareData(final List<String> inputLines) {
        List<String> board = new ArrayList<>();
        for (String line : inputLines) {
            if (line.isBlank()) {
                ROWS = board.size();
                COLS = board.getFirst().length();
                BOARD_PART_ONE = new char[ROWS][COLS];
                BOARD_PART_TWO = new char[ROWS][];
                for (int i = 0; i < board.size(); i++) {
                    BOARD_PART_ONE[i] = board.get(i).toCharArray();
                    BOARD_PART_TWO[i] = board.get(i)
                            .replaceAll(WALL_STR, RESIZING_MAP.get(WALL_STR))
                            .replaceAll(BOX_STR, RESIZING_MAP.get(BOX_STR))
                            .replaceAll("\\.", RESIZING_MAP.get(FLOOR_STR))
                            .replaceAll(ROBOT_STR, RESIZING_MAP.get(ROBOT_STR))
                            .toCharArray();
                }
                COLS_PART_TWO = BOARD_PART_TWO[0].length;
                for (int i = 0; i < ROWS; i++) {
                    for (int j = 0; j < COLS_PART_TWO; j++) {
                        if (BOARD_PART_TWO[i][j] == ROBOT) {
                            ROBOT_POSITION_PART_TWO = new Position(i, j);
                            break;
                        }
                    }
                }
                continue;
            }
            if (line.contains(String.valueOf(WALL))) {
                board.add(line);
                if (line.contains(String.valueOf(ROBOT))) {
                    ROBOT_POSITION_PART_ONE = new Position(board.size() - 1, line.indexOf(ROBOT));
                }
            } else {
                MOVES_LIST.addAll(line.chars()
                        .mapToObj(c -> (char) c)
                        .toList()
                );
            }
        }
    }


    public static void partOne() {
        for (char moveDir : MOVES_LIST) {
            int roboRow = ROBOT_POSITION_PART_ONE.row();
            int roboCol = ROBOT_POSITION_PART_ONE.col();
            MoveInBoard move = getMoveValues(moveDir);

            int newRow = roboRow + move.row();
            int newCol = roboCol + move.col();
            char destinationSymbol = BOARD_PART_ONE[newRow][newCol];
            if (destinationSymbol == WALL) continue;

            if (destinationSymbol == BOX) {
                boolean pushed = pushBoxIfPossible(roboRow, roboCol, move, BOARD_PART_ONE);
                if (pushed) {
                    ROBOT_POSITION_PART_ONE = new Position(newRow, newCol);
                    BOARD_PART_ONE[roboRow][roboCol] = FLOOR;
                }
            } else {
                ROBOT_POSITION_PART_ONE = new Position(newRow, newCol);
                BOARD_PART_ONE[newRow][newCol] = ROBOT;
                BOARD_PART_ONE[roboRow][roboCol] = FLOOR;
            }
        }
        int sum = calculateGpsCoordinateValuePartOne();
        System.out.println("PartOne: sum = " + sum);
    }

    public static void partTwo() {
        for (char moveDir : MOVES_LIST) {
            int roboRow = ROBOT_POSITION_PART_TWO.row();
            int roboCol = ROBOT_POSITION_PART_TWO.col();
            MoveInBoard move = getMoveValues(moveDir);

            int newRow = roboRow + move.row();
            int newCol = roboCol + move.col();
            char destinationSymbol = BOARD_PART_TWO[newRow][newCol];
            if (destinationSymbol == WALL) continue;

            if (destinationSymbol == FLOOR) {
                BOARD_PART_TWO[newRow][newCol] = ROBOT;
                BOARD_PART_TWO[roboRow][roboCol] = FLOOR;
                ROBOT_POSITION_PART_TWO = new Position(newRow, newCol);
            } else {
                boolean isPushed = pushBoxIfPossiblePartTwo(roboRow, roboCol, move);
                if (isPushed) {
                    ROBOT_POSITION_PART_TWO = new Position(newRow, newCol);
                    BOARD_PART_TWO[newRow][newCol] = ROBOT;
                    BOARD_PART_TWO[roboRow][roboCol] = FLOOR;
                }

            }
        }
        int sum = calculateGpsCoordinateValuePartTwo();
        System.out.println("PartTwo: sum = " + sum);
    }


    public static void main(String[] args) throws IOException {
        String pathToInputFile = "src/main/resources/2024.day15/input.txt";
        List<String> inputLines = MyUtils.getInputLines(pathToInputFile);

        prepareData(inputLines);
        partOne();
        partTwo();
    }
}

/*
    PartOne: sum = 1371036
    PartTwo: sum = 1392847
 */