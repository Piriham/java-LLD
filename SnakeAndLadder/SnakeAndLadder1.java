import java.util.*;
enum EntityType {
    SNAKE,LADDER;
}
abstract class BoardEntity {
    int start;
    int end;
    EntityType et;
    BoardEntity(int start,int end,EntityType et) {
        this.start = start;
        this.end = end;
        this.et = et;
    }
    // to be implemented by subclasses
    public abstract int getEnd();

    int getStart() {
        return start;
    }
    EntityType getType() {
        return et;
    }
};
class Snake extends BoardEntity {
    Snake(int tail,int head) {
        super(head,tail,EntityType.SNAKE);
    }
    @Override 
    public int getEnd() {
        return end;
    }
};
class Ladder extends BoardEntity {
    Ladder(int bottom,int top) {
        super(bottom,top,EntityType.LADDER);
    }
    @Override
    public int getEnd() {
        return end;
    }
};
class Player {
    String name;
    int currentPos = 0;
    Player(String name) {
        this.name = name;
    }
}
class Dice {
    private int faces;
    private Random r = new Random();
    Dice(int faces) {
        this.faces = faces;
    }
    int rollDice() {
        return 1 + r.nextInt(faces);
        // generates 0..faces-1, we add 1 for 1 to faces
    }
}
class Board {
    private int size;
    private Map <Integer,BoardEntity> entities = new HashMap<>();
    Board(int size) {
        this.size = size;
    };
    void addEntity(BoardEntity e) {
        entities.put(e.getStart(),e);
    }
    int getSize() {
        return size;
    }
    BoardEntity getEntityAtCell(int cell) {
        return entities.get(cell);
    }
}
class GameController {
    private Board board;
    private Dice dice;
    private Queue <Player> players = new LinkedList<>();
    GameController(Board board,Dice dice,List <Player> playerList) {
        this.board = board;
        this.dice = dice;
        players.addAll(playerList);
    }
    void play() {
        while(players.size()>1) {
            Player curr = players.poll();
            int roll = dice.rollDice();
            int pos = curr.currentPos+roll;
            // if the position exceeds the size, add player to back of queue and continue
            if (pos>board.getSize()) {
                System.out.println("Roll exceeded size");
                players.add(curr);
                continue;
            }
            // else position is valid, check if any entities there
            BoardEntity e =board.getEntityAtCell(pos);
            if (e!=null) {
                pos = e.getEnd();
            }
            curr.currentPos = pos;
            System.out.println("Player "+curr.name+" rolled "+roll+" and is at position "+pos);
            if (pos == board.getSize()) {
                System.out.println("Player "+curr.name+" won ");
                continue;
            }
            // player didnt win yet, add to end of queue
            players.add(curr);
         }
    }
}
public class SnakeAndLadder1 {
    public static void main(String[] args) {
        Board b = new Board(100);
        b.addEntity(new Ladder(5, 15));
        b.addEntity(new Ladder(54, 80));
        b.addEntity(new Ladder(25, 32));
        b.addEntity(new Snake(12, 7));
        b.addEntity(new Snake(99, 70));
        b.addEntity(new Snake(34, 22));
        Dice dice = new Dice(6);

        List <Player> playerList = new ArrayList<>();
        playerList.add(new Player("Piriham"));
        playerList.add(new Player("Piriham1"));
        playerList.add(new Player("Piriham2"));
        GameController gc = new GameController(b, dice, playerList);
        gc.play();
        }
    }

