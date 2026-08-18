

import java.util.*;

enum EntityType {
    SNAKE, LADDER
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
    // get start
    public int getStart() {
        return start;
    }
    // get type
    public EntityType getEntityType() {
        return et;
    }
    // get end => implemented by subsclasses
    public abstract int getEnd();
}
class Snake extends BoardEntity {
    // constructor
    Snake(int head,int tail) {
        super(head,tail,EntityType.SNAKE);
    }
    @Override
    public int getEnd() {
        return end;
    }
}
class Ladder extends BoardEntity {
    // constructor
    Ladder(int bottom,int top) {
        super(bottom,top,EntityType.LADDER);
    }
    @Override
    public int getEnd() {
        return end;
    }
}
class Dice {
    private int faces;
    private Random random = new Random();
    Dice(int faces) {
        this.faces = faces;
    }
    int roll() {
        //      0 to faces - 1 => we do +1 to get 1....faces
        return random.nextInt(faces)+1;
    }
}
class Player {
    String name;
    int position = 0;
    Player(String name) {
        this.name = name;
    }
}
class Board {
    private int size;
    private Map<Integer,BoardEntity> mpp = new HashMap<>();

    Board(int size) {
        this.size = size;
    }

    void addEntity(BoardEntity e) {
        // identify each entity by its start value
        mpp.put(e.getStart(),e);
    }
    int getSize() {
        return size;
    }
    // O(1) lookup: is there a snake or ladder at this position
    BoardEntity EntityAtCell(int cell) {
        return mpp.get(cell);
    }
}
class Game {
    private Board board;
    private Dice dice;
    private Queue <Player> players = new LinkedList<>();
    // Constructor
    Game(Board board,Dice dice,List <Player> playerList) {
        this.board = board;
        this.dice = dice;
        // add all players to a LL
        players.addAll(playerList);
    }
    void play() {
        // as long as we have more than 1 player we continue
        while(players.size()>1) {
            // the current player is at the front of the queue
            Player current = players.poll();
            int roll = dice.roll();
            int next = current.position + roll;

            // if next position overflows from board
            if (next>board.getSize()) {
                // add player to back of queue
                players.add(current);
                continue;
            }
            // what is entity at next position
            BoardEntity e = board.EntityAtCell(next);
            // if the entity is not null, next pos will be end of either snake or ladder
            if (e!=null) {
                next = e.getEnd();
            }
            // check if player has reached end
            current.position = next;
            System.out.println("Player " + current.name + " rolled "+roll+" and reached position "+current.position);
            // reached the last cell
            if (current.position == board.getSize()) {
                System.out.println("Player "+current.name+" has won!");
                // do not add the player to queue again
                continue;
            }
            // add the player to back of queue again
            players.add(current);
        }
    }
}
public class SnakeAndLadder {
    public static void main(String[] args) {
        Board board = new Board(100);

        // ladders (bottom → top)
        board.addEntity(new Ladder(3, 22));
        board.addEntity(new Ladder(5, 8));
        board.addEntity(new Ladder(11, 26));
        board.addEntity(new Ladder(20, 29));

        // snakes (head → tail)
        board.addEntity(new Snake(27, 1));
        board.addEntity(new Snake(21, 9));
        board.addEntity(new Snake(99, 54));
        board.addEntity(new Snake(17, 4));

        Dice dice = new Dice(6);

        List<Player> players = Arrays.asList(
            new Player("Alice"),
            new Player("Bob")
        );

        new Game(board, dice, players).play();
        }
    }

