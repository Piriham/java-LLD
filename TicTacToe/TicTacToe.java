import java.util.Scanner;

enum Symbol {
    X, O, EMPTY;
}
interface PlayerStrategy {
    public int[] makeMove(Board board); 
}

class HumanStrategy implements PlayerStrategy {
    Scanner sc = new Scanner(System.in);
    String name;
    HumanStrategy(String name) {
        this.name = name;
    }
    @Override
    public int[] makeMove(Board board) {
        while(true) {
            System.out.println(name + " enter row and column");
            int row = sc.nextInt();
            int col = sc.nextInt();
            if (board.isValid(row,col)) return new int[] {row,col};
            System.out.println("Invalid move, try again");
        }
    }
}
// class AIStrategy implements PlayerStrategy { logic for AI move};

class Player {
    String name;
    PlayerStrategy ps;
    Symbol symbol;
    Player(String name,PlayerStrategy ps, Symbol symbol) {
        this.name = name;
        this.ps = ps;
        this.symbol = symbol;
    } 
}
class Board {
    Symbol[][] grid;
    int size;
    // initialization   
    Board(int size) {
        this.size = size;
        grid = new Symbol[size][size];
        for (int i = 0;i<size;i++) {
            for (int j = 0;j<size;j++) {
                grid[i][j] = Symbol.EMPTY;
            }
        }
    }
    Boolean isValid(int row,int col) {
        return row<size && col<size && row>=0 && col>=0 && grid[row][col] == Symbol.EMPTY;
    }
    void makeMove(int row, int col, Symbol s) {
        grid[row][col] = s;
    }
    Boolean isFull() {
        for(int i= 0;i<size;i++) {
            for (int j = 0;j<size;j++) {
                if (grid[i][j]==Symbol.EMPTY) return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }
    Boolean checkWinner(Symbol s) {
        // rows
        for (int i = 0;i<size;i++) {
            Boolean win = true;
            for (int j =0;j<size;j++) {
                if (grid[i][j]!=s) {
                    win = false;
                    break;
                }
            }
            if (win) return Boolean.TRUE;
        }
        // cols
        for (int j = 0;j<size;j++) {
            Boolean win = true;
            for (int i=0;i<size;i++) {
                if (grid[i][j]!=s) 
                    {win = false;
                    break;
                    }
            }
            if (win) return Boolean.TRUE;
        }
        // diagonal
        Boolean diag = Boolean.TRUE;
        for (int i= 0;i<size;i++) {
            if (grid[i][i]!=s) {
                diag = Boolean.FALSE;
                break;
            }
        }
        if (diag) return Boolean.TRUE;
        // reverse diagonal
        Boolean revDiag = Boolean.TRUE;
        for (int i = 0;i<size;i++) {
            if (grid[i][size-i-1]!=s) {
                revDiag = Boolean.FALSE;
                break;
            };
        }
        return revDiag;
    }
    void print() {
        for (int i = 0;i<size;i++) {
            for (int j = 0;j<size;j++) {
                System.out.print(grid[i][j]==Symbol.EMPTY?" . ":" "+grid[i][j]+" ");
            }
            System.out.println();
        }
    }
}
class GameController {
    Board board;
    Player[] players;
    int currentIndex = 0;

    GameController(Player p1, Player p2,int boardSize) {
        this.board = new Board(boardSize);
        this.players = new Player[]{p1,p2};
    }
    void play() {
        while(true) {
            board.print();
            Player current = players[currentIndex];
            System.out.println(current.name+" is making move, with symbol: "+current.symbol);
            int[] move = current.ps.makeMove(board);
            board.makeMove(move[0],move[1], current.symbol);

            if (board.checkWinner(current.symbol)) {
                board.print();
                System.out.println(current.name + " wins!");
                return;
            }
            if (board.isFull()) {
                board.print();
                System.out.println("Draw");
                return;
            }
            currentIndex = (currentIndex+1)%2;
        }
    }
}
public class TicTacToe {
    public static void main(String[] args) {
        Player p1 = new Player("Piri",new HumanStrategy("Piri"),Symbol.X);
        Player p2 = new Player("Ham",new HumanStrategy("Ham"),Symbol.O);
        GameController game = new GameController(p1, p2, 3);
        game.play();
    }
}
