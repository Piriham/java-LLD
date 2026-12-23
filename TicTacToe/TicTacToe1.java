import java.util.*;
enum Symbol {
    X, O, EMPTY;
};
class Player {
    Symbol s;
    PlayerStrategy ps;
    String name;
    Player(Symbol s,PlayerStrategy ps,String name) {
        this.s = s;
        this.ps = ps;
        this.name = name;
    }
}
interface PlayerStrategy {
    // overriden by implementing classes
    int[] makeMove(Board board);
}
class HumanStrategy implements PlayerStrategy {
    String name;
    Scanner scanner = new Scanner(System.in);

    HumanStrategy(String name) {
        this.name = name;
    }
    @Override 
    public int [] makeMove(Board board) {
        while(true) {
            System.out.println("Enter row and column where you want to place symbol");
            int row;
            int col;
            row = scanner.nextInt();
            col = scanner.nextInt();
            if (board.isValid(row, col)) return new int[] {row,col};
            System.out.println("Invalid move");
        }
    }
}
class Board {
    int size;
    Symbol[][] grid;
    Board(int size) {
        this.size = size;
        grid = new Symbol[size][size];
        for (int i = 0;i<size;i++) {
            for (int j =0;j<size;j++) {
                grid[i][j] = Symbol.EMPTY;
            }
        }
    }
    boolean isValid(int row,int col) {
        return row>=0 && col>=0 && row<=size-1 && col<=size-1 && grid[row][col]==Symbol.EMPTY;
    }
    void makeMove(int row,int col,Symbol symbol) {
        grid[row][col] = symbol;
    }
    boolean isWin(Symbol s) {
        // row win
        for (int i = 0;i<size;i++) {
            boolean rowWin = true;
            for (int j = 0;j<size;j++) {
                if (grid[i][j]!=s) {
                    rowWin = false;
                    break;
                }
            }
            if (rowWin) return true;
        }
        // col win
        for (int j = 0;j<size;j++) {
            boolean colWin = true;
            for (int i = 0;i<size;i++) {
                if (grid[i][j]!=s) {
                    colWin = false;
                    break;
                }
            }
            if (colWin) return true;
        }
        // diagonal win
        int r = 0;
        int c = 0;
        boolean diagWin = true;
        while(r<=size-1 && c<=size-1) {
            if (grid[r][c]!=s) {
                diagWin = false;
                break;
            }
            r++;
            c++;
        }
        if (diagWin) return true;
        // cross diagonal win
        r = 0;
        c = size-1;
        boolean crossDiag = true;
        while(r<=size-1 && c>=0) {
            if (grid[r][c]!=s) {
                crossDiag = false;
                break;
            }
            r++;
            c--;
        }
        if (crossDiag) return true;
        // did not win
        return false;
    }
    boolean isFull() {
        for (int i = 0;i<size;i++) {
            for (int j = 0;j<size;j++) {
                if (grid[i][j]==Symbol.EMPTY) return false;
            }
        }
        return true;
    }
    void print() {
        System.out.println("-------");
        for (int i = 0;i<size;i++) {
            System.out.print("|");
            for (int j = 0;j<size;j++) {
                System.out.print(grid[i][j]==Symbol.EMPTY?".|":grid[i][j]+"|");
            }
            System.out.println();
            System.out.println("-------");
        }
    }
}
class GameController {
    Board board;
    Player[] players;
    int currIndex = 0;
    GameController(Player p1,Player p2,int size) {
        this.board = new Board(size);
        this.players = new Player[] {p1,p2};
    }
    void play() {
        while(true) {
            board.print();
            Player current = players[currIndex];
            System.out.println(current.name + "'s turn, " + " with symbol "+current.s);
            int[] moves = current.ps.makeMove(board);
            board.makeMove(moves[0], moves[1], current.s);
            if (board.isWin(current.s)) {
                board.print();
                System.out.println("Player "+current.name+" won");
                break;
            }
            if (board.isFull()) {
                System.out.println("Board is full, game draw");
                break;
            }
            currIndex = (currIndex+1)%2;
        }
    }
}
public class TicTacToe1 {
    public static void main(String[] args) {
        Player p1 = new Player(Symbol.O,new HumanStrategy("poplu"), "poplu");
        Player p2 = new Player(Symbol.X,new HumanStrategy("koplu"), "koplu");
        GameController gc = new GameController(p1, p2,3);
        gc.play();
    }
}
