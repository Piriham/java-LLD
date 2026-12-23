import java.util.*;

enum Color {
    BLACK, WHITE;
}
enum PieceType {
    KING, QUEEN, ROOK, KNIGHT, BISHOP, PAWN;
}
class Position {
    int row; int col;
    Position(int row, int col) {
        this.row = row;
        this.col = col;
    }
    boolean isValid(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }
    @Override
    public String toString() {
        return "( " + row + " , " + col + " )";
    }
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Position)) return false;
        Position p = (Position) o;
        return p.row == row && p.col == col;
    }
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}

abstract class Piece {
    protected Color color;
    protected PieceType type;
    protected Position position;
    protected boolean hasMoved = false;

    Piece(Color color, PieceType type, Position position) {
        this.color = color;
        this.type = type;
        this.position = position;
    }

    public abstract boolean isValidMove(Position to, Board board);

    public boolean isEmptyOrEnemy(Position to, Board board) {
        Piece target = board.getPiece(to);
        return target == null || target.color != this.color;
    }
    public boolean isPathClear(Position to, Board board) {
        int rowDir = Integer.signum(to.row - position.row);
        int colDir = Integer.signum(to.col - position.col);
        int r = position.row + rowDir;
        int c = position.col + colDir;
        while (r != to.row || c != to.col) {
            if (board.getPiece(new Position(r, c)) != null) return false;
            r += rowDir;
            c += colDir;
        }
        return true;
    }
    Color getColor() { return color; }
    PieceType getType() { return type; }
    Position getPosition() { return position; }
    void setPosition(Position position) {
        this.position = position;
        hasMoved = true;
    }
    @Override
    public String toString() {
        if (type == PieceType.KNIGHT) return color.toString().charAt(0) + "" + "N";
        return color.toString().charAt(0) + "" + type.toString().charAt(0);
    }
}
class King extends Piece {
    King(Color color, Position position) {
        super(color, PieceType.KING, position);
    }
    @Override
    public boolean isValidMove(Position to, Board board) {
        int rowDiff = Math.abs(to.row - position.row);
        int colDiff = Math.abs(to.col - position.col);
        return rowDiff <= 1 && colDiff <= 1 && !(rowDiff == 0 && colDiff == 0) && isEmptyOrEnemy(to, board);
    }
}
class Queen extends Piece {
    Queen(Color color, Position position) {
        super(color, PieceType.QUEEN, position);
    }
    @Override
    public boolean isValidMove(Position to, Board board) {
        int rowDiff = Math.abs(to.row - position.row);
        int colDiff = Math.abs(to.col - position.col);
        boolean straightLine = to.row == position.row || to.col == position.col;
        boolean diagonal = rowDiff == colDiff;
        return (straightLine || diagonal) && isEmptyOrEnemy(to, board) && isPathClear(to, board);
    }
}
class Rook extends Piece {
    Rook(Color color, Position position) {
        super(color, PieceType.ROOK, position);
    }
    @Override
    public boolean isValidMove(Position to, Board board) {
        boolean isStraightLine = to.row == position.row || to.col == position.col;
        return isStraightLine && isPathClear(to, board) && isEmptyOrEnemy(to, board);
    }
}
class Bishop extends Piece {
    Bishop(Color color, Position position) {
        super(color, PieceType.BISHOP, position);
    }
    @Override
    public boolean isValidMove(Position to, Board board) {
        int rowDiff = Math.abs(to.row - position.row);
        int colDiff = Math.abs(to.col - position.col);
        boolean diagonal = rowDiff == colDiff;
        return diagonal && isEmptyOrEnemy(to, board) && isPathClear(to, board);
    }
}
class Knight extends Piece {
    Knight(Color color, Position position) {
        super(color, PieceType.KNIGHT, position);
    }
    @Override
    public boolean isValidMove(Position to, Board board) {
        int rowDiff = Math.abs(to.row - position.row);
        int colDiff = Math.abs(to.col - position.col);
        // FIX: parentheses - the L-shape check must be grouped before && isEmptyOrEnemy
        return ((rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2)) && isEmptyOrEnemy(to, board);
    }
}
class Pawn extends Piece {
    Pawn(Color color, Position position) {
        super(color, PieceType.PAWN, position);
    }
    @Override
    public boolean isValidMove(Position to, Board board) {
        int rowDiff = to.row - position.row;
        int colDiff = Math.abs(to.col - position.col);
        int direction = (color == Color.WHITE) ? -1 : 1;

        // one step forward
        if (colDiff == 0 && rowDiff == direction && board.getPiece(to) == null) return true;
        // two steps forward: FIX - no side effects, and the square in between must be empty
        if (colDiff == 0 && rowDiff == 2 * direction && !hasMoved
                && board.getPiece(to) == null
                && board.getPiece(new Position(position.row + direction, position.col)) == null) {
            return true;
        }
        // diagonal capture
        if (colDiff == 1 && rowDiff == direction) {
            Piece target = board.getPiece(to);
            return target != null && target.color != this.color;
        }
        return false;
    }
}
class Board {
    private Piece[][] grid = new Piece[8][8];

    Board() {
        setupBoard();
    }
    private void setupBoard() {
        // FIX: Knight goes next to the Rook, Bishop next to the King/Queen
        grid[7][0] = new Rook(Color.WHITE, new Position(7, 0));
        grid[7][1] = new Knight(Color.WHITE, new Position(7, 1));
        grid[7][2] = new Bishop(Color.WHITE, new Position(7, 2));
        grid[7][3] = new Queen(Color.WHITE, new Position(7, 3));
        grid[7][4] = new King(Color.WHITE, new Position(7, 4));
        grid[7][5] = new Bishop(Color.WHITE, new Position(7, 5));
        grid[7][6] = new Knight(Color.WHITE, new Position(7, 6));
        grid[7][7] = new Rook(Color.WHITE, new Position(7, 7));
        for (int c = 0; c < 8; c++) {
            grid[6][c] = new Pawn(Color.WHITE, new Position(6, c));
        }

        grid[0][0] = new Rook(Color.BLACK, new Position(0, 0));
        grid[0][1] = new Knight(Color.BLACK, new Position(0, 1));
        grid[0][2] = new Bishop(Color.BLACK, new Position(0, 2));
        grid[0][3] = new Queen(Color.BLACK, new Position(0, 3));
        grid[0][4] = new King(Color.BLACK, new Position(0, 4));
        grid[0][5] = new Bishop(Color.BLACK, new Position(0, 5));
        grid[0][6] = new Knight(Color.BLACK, new Position(0, 6));
        grid[0][7] = new Rook(Color.BLACK, new Position(0, 7));
        for (int c = 0; c < 8; c++) {
            grid[1][c] = new Pawn(Color.BLACK, new Position(1, c));
        }
    }
    Piece getPiece(Position pos) {
        if (!pos.isValid(pos.row, pos.col)) return null;
        return grid[pos.row][pos.col];
    }
    // FIX: used to restore a captured piece when undoing a trial move
    void setPiece(Position pos, Piece p) {
        grid[pos.row][pos.col] = p;
    }
    void movePiece(Position from, Position to) {
        Piece p = grid[from.row][from.col];
        grid[to.row][to.col] = p;
        grid[from.row][from.col] = null;
        p.setPosition(to);
    }
    Position findKing(Color color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getType() == PieceType.KING && p.getColor() == color) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }
    boolean isCheck(Color color) {
        Position kingPos = findKing(color);
        if (kingPos == null) return false;
        Color enemy = (color == Color.WHITE) ? Color.BLACK : Color.WHITE;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == enemy && p.isValidMove(kingPos, this)) {
                    return true;
                }
            }
        }
        return false;
    }
    void print() {
        System.out.println("   0  1  2  3  4  5  6  7");
        for (int r = 0; r < 8; r++) {
            System.out.print(r + " ");
            for (int c = 0; c < 8; c++) {
                System.out.print(grid[r][c] == null ? " . " : grid[r][c].toString() + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
}
class Player {
    String name;
    Color color;
    Player(String name, Color color) {
        this.name = name;
        this.color = color;
    }
}
class PlayGame {
    Board board;
    Player[] players;
    int currentIndex = 0;
    Scanner scanner; // FIX: single shared Scanner

    PlayGame(Player white, Player black, Scanner scanner) {
        board = new Board();
        players = new Player[]{white, black};
        this.scanner = scanner;
    }
    private int readInt() {
        while (!scanner.hasNextInt()) {
            System.out.println("Enter a number 0-7");
            scanner.next();
        }
        return scanner.nextInt();
    }
    void play() {
        while (true) {
            board.print();
            Player current = players[currentIndex];
            System.out.println(current.name + "'s turn (" + current.color + ")");

            if (board.isCheck(current.color)) {
                System.out.println("You are in CHECK!");
            }

            System.out.println("Enter row and column of piece you want to move");
            int fr = readInt();
            int fc = readInt();

            System.out.println("Enter row and column of place where you want to move");
            int tr = readInt();
            int tc = readInt();

            Position from = new Position(fr, fc);
            Position to = new Position(tr, tc);

            if (!isLegalMove(current.color, from, to)) {
                System.out.println("Illegal move. Try again");
                continue;
            }
            board.movePiece(from, to);

            Color opponent = (current.color == Color.WHITE) ? Color.BLACK : Color.WHITE;
            boolean inCheck = board.isCheck(opponent);
            if (!anyLegalMoves(opponent)) {
                board.print();
                System.out.println(inCheck ? current.name + " wins! Checkmate!" : "Stalemate! Draw.");
                return;
            }

            currentIndex = (currentIndex + 1) % 2;
        }
    }
    private boolean isLegalMove(Color color, Position from, Position to) {
        if (!from.isValid(from.row, from.col) || !to.isValid(to.row, to.col)) return false;
        Piece piece = board.getPiece(from);
        if (piece == null || piece.getColor() != color) return false;
        if (!piece.isValidMove(to, board)) return false;

        // simulate the move
        Piece captured = board.getPiece(to);
        boolean hadMoved = piece.hasMoved;
        board.movePiece(from, to);
        boolean leavesInCheck = board.isCheck(color);
        // FIX: full undo - move back, restore captured piece and hasMoved flag
        board.movePiece(to, from);
        piece.hasMoved = hadMoved;
        board.setPiece(to, captured);

        return !leavesInCheck;
    }
    private boolean anyLegalMoves(Color color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = board.getPiece(new Position(r, c));
                if (p == null || p.getColor() != color) continue;
                for (int tr = 0; tr < 8; tr++) {
                    for (int tc = 0; tc < 8; tc++) {
                        if (isLegalMove(color, new Position(r, c), new Position(tr, tc))) return true;
                    }
                }
            }
        }
        return false;
    }
}

public class Chess {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter white player name");
        String w = sc.nextLine();
        System.out.println("Enter black player name");
        String b = sc.nextLine();
        Player white = new Player(w, Color.WHITE);
        Player black = new Player(b, Color.BLACK);
        new PlayGame(white, black, sc).play();
    }
}