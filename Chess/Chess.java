import java.util.Scanner;
import java.util.*;

enum Color {
    BLACK, WHITE;
}
enum PieceType {
    KING, QUEEN, ROOK, KNIGHT, BISHOP, PAWN;
}
class Position {
    int row;int col;
    // default constructor
    Position(int row,int col) {
        this.row = row;
        this.col = col;
    }
    // to check if position is valid
    boolean isValid(int row,int col) {
        return row>=0 && row<8 && col>=0 && col<8;
    }
    // To print position
    @Override
    public String toString() {
        return "( " + row+" , "+col+" )";
    }
    // To check if two positions are equivalent
    @Override
    public boolean equals(Object o) {
        // if the object is not of type position, return false
        if (!(o instanceof Position)) return false;
        // typecasting o into a position
        Position p = (Position) o;
        return p.row == row && p.col == col;
    }
}
// abstract class that is concretely implemented by each piece type
abstract class Piece {
    protected Color color;
    protected PieceType type;
    protected Position position;
    protected boolean hasMoved = false;

    Piece(Color color,PieceType type,Position position) {
        this.color = color;
        this.type = type;
        this.position = position;
    }

    // Template method - subclasses will implement move logic
    public abstract boolean isValidMove(Position to,Board board);

    // helper - is destination empty or has piece
    public boolean isEmptyOrEnemy(Position to, Board board) {
        Piece target = board.getPiece(to);
        return target == null || target.color != this.color;
    }
    // helper - is path clear between target and current position
    public boolean isPathClear(Position to, Board board) {
        int rowDir = Integer.signum(to.row - position.row);
        int colDir = Integer.signum(to.col - position.col);
        int r = position.row + rowDir;
        int c = position.col + colDir;
        while(r!=to.row || c!=to.col) {
            if (board.getPiece(new Position(r,c))!=null) return false;
            r+=rowDir;
            c+=colDir;
        }
        return true;
    }
    Color getColor() {
        return color;
    }
    PieceType getType() {
        return type;
    }
    Position getPosition() {
        return position;
    }
    void setPosition(Position position) {
        this.position = position;
        hasMoved = true;
    }
    @Override
    public String toString() {
        // Compact 2-char label for board display: first letter of color + first letter of type.
        // e.g. WHITE KING -> "WK". The "" forces String concatenation so the chars
        // print as text (without a String operand, 'W' + 'K' would do int arithmetic).
        if (type == PieceType.KNIGHT) return color.toString().charAt(0) + ""+"N";
        return color.toString().charAt(0) + ""+type.toString().charAt(0);
    }
}
class King extends Piece {
    // constructor for King
    King(Color color,Position position) {
        // calls superclass constructor
        super(color,PieceType.KING,position);
    }
    // move validation
    @Override
    public boolean isValidMove(Position to, Board board) {
        int rowDiff = Math.abs(to.row - position.row);
        int colDiff = Math.abs(to.col - position.col);

        return rowDiff<=1 && colDiff <= 1 && !(rowDiff == 0 && colDiff == 0) && isEmptyOrEnemy(to, board);
    }
}
class Queen extends Piece {
    // constructor for Queen
    Queen(Color color, Position position) {
        // calls superclass constructor
        super(color,PieceType.QUEEN,position);
    }
    // move validator
    @Override
    public boolean isValidMove(Position to,Board board) {
        int rowDiff = Math.abs(to.row - position.row);
        int colDiff = Math.abs(to.col - position.col);

        boolean straightLine = to.row == position.row || to.col == position.col;
        boolean diagonal = rowDiff == colDiff;

        return (straightLine || diagonal) && isEmptyOrEnemy(to, board) && isPathClear(to, board);
    }
}
class Rook extends Piece {
    // constructor for Rook
    Rook(Color color, Position position) {
        // calls superclass construcor
        super(color,PieceType.ROOK,position);
    }
    // move validator
    @Override
    public boolean isValidMove(Position to,Board board) {
        // not reqd
        // int rowDiff = Math.abs(to.row - position.row);
        // int colDiff = Math.abs(to.col - position.col);

        boolean isStraightLine = to.row == position.row || to.col == position.col;
        return isStraightLine && isPathClear(to, board) && isEmptyOrEnemy(to, board);
    }
}
class Bishop extends Piece {
    // constructor for Bishop
    Bishop(Color color,Position position) {
        // call superclass constructor
        super(color,PieceType.BISHOP,position);
    }
    // move validator
    @Override
    public boolean isValidMove(Position to,Board board) {
        int rowDiff = Math.abs(to.row-position.row);
        int colDiff = Math.abs(to.col-position.col);

        boolean diagonal = rowDiff == colDiff;
        return diagonal && isEmptyOrEnemy(to, board) && isPathClear(to, board);
    }
}
class Knight extends Piece {
    // constructor for Knight
    Knight(Color color, Position position) {
        // call superclass constrctor
        super(color,PieceType.KNIGHT,position);
    }
    @Override
    public boolean isValidMove(Position to,Board boad) {
        int rowDiff = Math.abs(to.row - position.row);
        int colDiff = Math.abs(to.col - position.col);

        return ((rowDiff == 2 && colDiff == 1) || (colDiff == 1 && rowDiff == 2) && isEmptyOrEnemy(to, boad)); 
    }
}
class Pawn extends Piece {
    Pawn(Color color,Position position) {
        super(color,PieceType.PAWN,position);
    }
    @Override
    public boolean isValidMove(Position to,Board board) {
        int rowDiff = to.row - position.row;
        int colDiff = Math.abs(to.col - position.col);

        int direction = (color == Color.WHITE)?-1:1;
        // move forward one step
        if (colDiff == 0 && rowDiff == direction && board.getPiece(to)==null) return true;
        // move forward two steps 
        if (colDiff == 0 && rowDiff == 2*direction && board.getPiece(to) == null && !hasMoved) {
            hasMoved = true;
            return true;
        }
        // diagonal capture
        if (colDiff == 1 && rowDiff == direction) {
            Piece target = board.getPiece(to);
            return target!=null && target.color != this.color;
        }
        return false;
    }
}
class Board {
    // creating board of size 8x8
    private Piece[][] grid = new Piece[8][8];
    // Constructor 
    Board() {
        setupBoard();
    }
    // setup function
    private void setupBoard() {
        grid[7][0] = new Rook(Color.WHITE,new Position(7, 0));
        grid[7][1] = new Bishop(Color.WHITE,new Position(7, 1));
        grid[7][2] = new Knight(Color.WHITE,new Position(7, 2));
        grid[7][3] = new Queen(Color.WHITE,new Position(7, 3));
        grid[7][4] = new King(Color.WHITE,new Position(7, 4));
        grid[7][5] = new Knight(Color.WHITE,new Position(7, 5));
        grid[7][6] = new Bishop(Color.WHITE,new Position(7, 6));
        grid[7][7] = new Rook(Color.WHITE,new Position(7, 7));
        for (int c=0;c<8;c++) {
            grid[6][c] = new Pawn(Color.WHITE,new Position(6,c));
        }

        grid[0][0] = new Rook(Color.BLACK,new Position(0, 0));
        grid[0][1] = new Bishop(Color.BLACK,new Position(0, 1));
        grid[0][2] = new Knight(Color.BLACK,new Position(0, 2));
        grid[0][3] = new Queen(Color.BLACK,new Position(0, 3));
        grid[0][4] = new King(Color.BLACK,new Position(0, 4));
        grid[0][5] = new Knight(Color.BLACK,new Position(0, 5));
        grid[0][6] = new Bishop(Color.BLACK,new Position(0, 6));
        grid[0][7] = new Rook(Color.BLACK,new Position(0, 7));
        for (int c=0;c<8;c++) {
            grid[1][c] = new Pawn(Color.BLACK,new Position(1,c));
        }
    }
    Piece getPiece(Position pos) {
        if (!pos.isValid(pos.row,pos.col)) return null;
        return grid[pos.row][pos.col];
    }

    void movePiece(Position from,Position to) {
        Piece p = grid[from.row][from.col];
        grid[to.row][to.col] = p;
        grid[from.row][from.col] = null;
        p.setPosition(to);
    }
    // find King of given color
    Position findKing(Color color) {
        for (int r=0;r<8;r++) {
            for (int c=0;c<8;c++) {
                Piece p = grid[r][c];
                if (p!=null && p.getType()==PieceType.KING && p.getColor() == color) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }
    // is King in check
    boolean isCheck(Color color) {
        Position kingPos = findKing(color);
        Color enemy = (color == Color.WHITE)?Color.BLACK:Color.WHITE;
        for (int r = 0;r<8;r++) {
            for (int c=0;c<8;c++) {
                Piece p = grid[r][c];
                if (p!=null && p.getColor()==enemy && p.isValidMove(kingPos,this)) {
                    return true;
                }
            }
        }
        return false;
    }
    void print() {
        System.out.println("   0  1  2  3  4  5  6  7");
        for (int r = 0;r<8;r++) {
            System.out.print(r+" ");
            for (int c=0;c<8;c++) {
                System.out.print(grid[r][c]==null?" . ":grid[r][c].toString()+" ");
            }
            System.out.println();
        }
        System.out.println();
    }
}
class Player {
    String name;
    Color color;
    Player(String name,Color color) {
        this.name = name;
        this.color = color;
    }
}
class PlayGame {
    Board board;
    Player[] players;
    int currentIndex = 0;
    Scanner scanner = new Scanner(System.in);

    PlayGame(Player white,Player black) {
        board = new Board();
        players = new Player[]{white,black};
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
            int fr = scanner.nextInt();
            int fc = scanner.nextInt();

            System.out.println("Enter row and column of place where you want to move");
            int tr = scanner.nextInt();
            int tc = scanner.nextInt();

            Position from = new Position(fr, fc);
            Position to = new Position(tr, tc);

            if (!isLegalMove(current.color, from, to)) {
                System.out.println("Illegal move. Try again");
                continue;
            }
            board.movePiece(from, to);

            Color opponent = (current.color == Color.WHITE) ? Color.BLACK : Color.WHITE;
            if (board.isCheck(opponent) && !anyLegalMoves(opponent)) {       // checkmate
                board.print();
                System.out.println(current.name + " wins! Checkmate!");
                return;
            }
            else if (!board.isCheck(opponent) && !anyLegalMoves(opponent)) { // stalemate
                board.print();
                System.out.println("Stalemate! Draw.");
                return;
            }

            currentIndex = (currentIndex + 1) % 2;
        }
    }
    private boolean isLegalMove(Color color,Position from,Position to) {
            Piece piece = board.getPiece(from);
            // if the piece is null or of opp color
            if (piece == null || piece.getColor()!=color) return false;
            // if the to position is out of bounds
            if (!to.isValid(to.row, to.col)) return false;
            // if the move is legal for said piece
            if (!piece.isValidMove(to, board)) return false;
            // leading to discovered check
            board.movePiece(from, to);
            boolean leavesInCheck = board.isCheck(color);
            // undo the mode
            board.movePiece(to, from);
            // if leaves in check => illegal move => hence the !
            return !leavesInCheck;
    }
    private boolean anyLegalMoves(Color color) {
            for (int r = 0;r<8;r++) {
                for (int c=0;c<8;c++) {
                    Piece p = board.getPiece(new Position(r, c));
                    if (p==null || p.getColor()!=color) continue;
                    for (int tr=0;tr<8;tr++) {
                        for (int tc=0;tc<8;tc++) {
                            Position from = new Position(r,c);
                            Position to = new Position(tr,tc);
                            if (isLegalMove(color, from, to)) return true;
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
        new PlayGame(white,black).play();
    }
}
