import java.util.*;
enum Color {
    BLACK,WHITE;
}
enum PieceType {
    PAWN,ROOK,BISHOP,KNIGHT,KING,QUEEN;
}
class Position {
    int row;
    int col;
    Position(int row,int col) {
        this.row = row;
        this.col = col;
    }
    boolean isValid(int row,int col) {
        return row>=0 && col>=0 && row<8 && col<8;
    }
    // to print position
    @Override 
    public String toString() {
        return "Position of piece is " + row + " , "+ col;
    }
    // to check if equal
    @Override 
    public boolean equals(Object o) {
        if (!(o instanceof Position)) return false;
        Position p = (Position)o;
        return p.row == row && p.col == col;
    }
}
class Player {
    String name;
    Color color;
    Player(String name,Color color) {
        this.name = name;
        this.color = color;
    }
    String getName() {
        return name;
    }
}
abstract class Piece {
    PieceType pieceType;
    Color color;
    Position position;
    boolean hasMoved = false;
    Piece(PieceType pieceType,Color color,Position position) {
        this.pieceType = pieceType;
        this.color = color;
        this.position = position;
    }
    // move validator to be implemented by respective pieces 
    public abstract boolean isValidMove(Position to,Board board);

    boolean isEmptyOrEnemy(Position to,Board board) {
        Piece p = board.getPiece(to);
        if (p==null || p.getColor() != this.color) return true;
        return false;
    }
    boolean isPathClear(Position to,Board board) {
        int rowDir = Integer.signum(to.row - position.row);
        int colDir = Integer.signum(to.col - position.col);
        int r = position.row+rowDir;
        int c = position.col+colDir;
        while(r!= to.row || c!=to.col) {
            if (board.getPiece(new Position(r,c))!=null) return false;
            r += rowDir;
            c += colDir;
        }
        return true;
    }
    Color getColor() {
        return color;
    }
    PieceType getPieceType() {
        return pieceType;
    }
    Position getPosition() {
        return position;
    }
    void setPosition(Position p) {
        this.position = p;
        hasMoved = true;
    }
    @Override 
    public String toString() {
        return color.toString().charAt(0)+""+(pieceType==PieceType.KNIGHT?"N":pieceType.toString().charAt(0));
    }
}
// concrete pieces
class King extends Piece {
    King(Color color,Position position) {
        super(PieceType.KING,color,position);
    }
    @Override 
    public boolean isValidMove(Position to,Board board) {
        int rowDiff = Math.abs(to.row-position.row);
        int colDiff = Math.abs(to.col-position.col);
        return rowDiff<=1 && colDiff<=1 && !(rowDiff==0 && colDiff==0) && isEmptyOrEnemy(to, board);
    }
}
class Queen extends Piece {
    Queen(Color color,Position position) {
        super(PieceType.QUEEN,color,position);
    }
    @Override 
    public boolean isValidMove(Position to,Board board) {
        int rowDiff = Math.abs(to.row-position.row);
        int colDiff = Math.abs(to.col-position.col);
        boolean straightLine = to.row == position.row || to.col == position.col;
        boolean diagonal = rowDiff == colDiff;
        return (straightLine || diagonal ) && isEmptyOrEnemy(to, board) && isPathClear(to, board);
    }
}
class Rook extends Piece {
    Rook(Color color,Position position) {
        super(PieceType.ROOK,color,position);
    }
    @Override 
    public boolean isValidMove(Position to,Board board) {
        int rowDiff = Math.abs(to.row-position.row);
        int colDiff = Math.abs(to.col-position.col);
        boolean straightLine = to.row == position.row || to.col == position.col;
        return straightLine && isEmptyOrEnemy(to, board) && isPathClear(to, board);
    }
}
class Bishop extends Piece {
    Bishop(Color color,Position position) {
        super(PieceType.BISHOP,color,position);
    }
    @Override 
    public boolean isValidMove(Position to,Board board) {
        int rowDiff = Math.abs(to.row-position.row);
        int colDiff = Math.abs(to.col-position.col);
        boolean diagonal = rowDiff == colDiff;
        return diagonal && isEmptyOrEnemy(to, board) && isPathClear(to, board);
    }
}
class Knight extends Piece {
    Knight(Color color,Position position) {
        super(PieceType.KNIGHT,color,position);
    }
    @Override 
    public boolean isValidMove(Position to,Board board) {
        int rowDiff = Math.abs(to.row-position.row);
        int colDiff = Math.abs(to.col-position.col);
        
        return ((rowDiff==1 && colDiff == 2) || (rowDiff == 2 && colDiff == 1)) && !(rowDiff==0 && colDiff==0) && isEmptyOrEnemy(to, board);
    }
}
class Pawn extends Piece {
    Pawn(Color color,Position position) {
        super(PieceType.PAWN,color,position);
    }
    @Override 
    public boolean isValidMove(Position to,Board board) {
        // white moves up, black moves down
        int direction = (color == Color.WHITE)?-1:1;

        int rowDiff = to.row-position.row;
        int colDiff = Math.abs(to.col-position.col);
        
        // move one step ahead
        if (colDiff == 0 && rowDiff==direction && board.getPiece(to)==null) return true;

        // move two steps ahead
        if (colDiff == 0 && rowDiff == 2*direction && !hasMoved && board.getPiece(to)==null && isPathClear(to, board)) return true;

        // diagonal capture
        if (colDiff == 1 && rowDiff == direction && board.getPiece(to)!=null && board.getPiece(to).color!=color) return true;
        
        return false;
        
    }
}
class Board {
    private Piece[][] grid = new Piece[8][8];
    Board() {
        setupBoard();
    }
    private void setupBoard() {
        grid[7][0] = new Rook(Color.WHITE,   new Position(7, 0));
        grid[7][1] = new Knight(Color.WHITE, new Position(7, 1));
        grid[7][2] = new Bishop(Color.WHITE, new Position(7, 2));
        grid[7][3] = new Queen(Color.WHITE,  new Position(7, 3));
        grid[7][4] = new King(Color.WHITE,   new Position(7, 4));
        grid[7][5] = new Bishop(Color.WHITE, new Position(7, 5));
        grid[7][6] = new Knight(Color.WHITE, new Position(7, 6));
        grid[7][7] = new Rook(Color.WHITE,   new Position(7, 7));
        for (int c = 0; c < 8; c++)
            grid[6][c] = new Pawn(Color.WHITE, new Position(6, c));

        // Black pieces — top (rows 0-1)
        grid[0][0] = new Rook(Color.BLACK,   new Position(0, 0));
        grid[0][1] = new Knight(Color.BLACK, new Position(0, 1));
        grid[0][2] = new Bishop(Color.BLACK, new Position(0, 2));
        grid[0][3] = new Queen(Color.BLACK,  new Position(0, 3));
        grid[0][4] = new King(Color.BLACK,   new Position(0, 4));
        grid[0][5] = new Bishop(Color.BLACK, new Position(0, 5));
        grid[0][6] = new Knight(Color.BLACK, new Position(0, 6));
        grid[0][7] = new Rook(Color.BLACK,   new Position(0, 7));
        for (int c = 0; c < 8; c++)
            grid[1][c] = new Pawn(Color.BLACK, new Position(1, c));
    }
    Piece getPiece(Position pos) {
        if (!pos.isValid(pos.row,pos.col)) return null;
        return grid[pos.row][pos.col];
    }
    void movePiece(Position from,Position to) {
        if (from==null || to==null) return;
        Piece p = grid[from.row][from.col];
        grid[from.row][from.col] = null;
        grid[to.row][to.col] = p;
        p.setPosition(to);
    }
    Position findKing(Color color) {
        for (int i = 0;i<8;i++) {
            for (int j=0;j<8;j++) {
                if (grid[i][j]!= null && grid[i][j].getPieceType()==PieceType.KING && grid[i][j].getColor()==color) {
                    return new Position(i, j);
                }
            }
        }
        return null;
    }
    boolean isInCheck(Color color) {
        Position kingPos = findKing(color);
        for (int i=  0;i<8;i++) {
            for (int j = 0;j<8;j++) {
                Piece p = grid[i][j];
                if (p!=null && p.isValidMove(kingPos,this) && p.color!=color) {
                    return true;
                }
            }
        }
        return false;
    }
    void print() {
        System.out.println("   0   1   2   3   4   5   6   7 ");
        for (int i = 0;i<8;i++) {
            System.out.print(i);
            for (int j = 0;j<8;j++) {
                if (grid[i][j]==null) System.out.print(" .  ");
                else System.out.print(" "+grid[i][j].toString()+" ");
            }
            System.out.println();
        }
        System.out.println();
    }
}
class GameController {
    Board board;
    Player[] players;
    int currIndex = 0;
    Scanner scanner = new Scanner(System.in);

    GameController(Player white,Player black) {
        // automatically sets up board
        board = new Board();
        players = new Player[]{white,black};
    }
    void play() {
        while(true) {
            Player current = players[currIndex];
            System.out.println(current.getName()+"'s turn "+current.color + " ");
            board.print();
            if (board.isInCheck(current.color)) {
                System.out.println("You are in check");
            }

            System.out.println("Row of piece you want to move");
            int fr = scanner.nextInt();
            System.out.println("Column of piece you want to move");
            int fc = scanner.nextInt();

            System.out.println("Row of place where you want to move piece");
            int tr = scanner.nextInt();
            System.out.println("Col of place where you want to move piece");
            int tc = scanner.nextInt();

            Position from = new Position(fr, fc);
            Position to = new Position(tr, tc);

            if (!isLegalMove(current.color,from,to)) {
                System.out.println("Illegal move, try again");
                continue;
            }
            board.movePiece(from, to);

            Color opponent = (current.color == Color.WHITE)?Color.BLACK:Color.WHITE;
            if (board.isInCheck(opponent) && !anyLegalMoves(opponent)) {
                board.print();
                System.out.println("Checkmate! Player "+current.name+" wins");
                return;
            }
            else if (!board.isInCheck(opponent) && !anyLegalMoves(opponent)) {
                board.print();
                System.out.println("Stalemate! Game Drawn");
                return;
            }
            currIndex = (currIndex+1)%2;
        }
    }
    private boolean isLegalMove(Color color,Position from,Position to) {
        Piece piece = board.getPiece(from);
        if (p == null || piece.color!=color) return false;
        if (!to.isValid(to.row,to.col)) return false;
        if (!piece.isValidMove(to, board)) return false;
        // check if moving the piece leaves the king in check
        board.movePiece(from, to);

        boolean leaveInCheck = board.isInCheck(color);

        board.movePiece(to, from);

        return !leaveInCheck;
    }
    private boolean anyLegalMoves(Color color) {
        for (int r=  0;r<8;r++) {
            for (int c = 0;c<8;c++) {
                Piece p = board.getPiece(new Position(r, c));
                if (p == null || p.getColor()!=color) continue;
                for (int tr = 0;tr<8;tr++) {
                    for (int tc = 0;tc<8;tc++) {
                        if (isLegalMove(color, new Position(r, c), new Position(tr, tc))) return true;
                    }
                }
            }
        }
        return false;
    }
}
public class Chess1 {
    public static void main(String[] args) {
        Player white = new Player("Piriham", Color.WHITE);
        Player black = new Player("Roy", Color.BLACK);
        GameController gc = new GameController(white, black);
        gc.play();
    }
}
