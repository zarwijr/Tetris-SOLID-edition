package Mino;

import java.util.Random;

/**
 * Factory for creating Mino instances.
 * Uses standard letter names: L, J, O, Z, S, BAR (I), T.
 */
public class MinoFactory {

    private final Random random;
    private final MinoType[] types;

    public MinoFactory() {
        this.random = new Random();
        this.types = MinoType.values();
    }

    public Mino createRandomMino() {
        MinoType type = types[random.nextInt(types.length)];
        return createMino(type);
    }

    public Mino createMino(MinoType type) {
        switch (type) {
            case L -> { return new Mino_L(); }
            case J -> { return new Mino_J(); }
            case O -> { return new Mino_O(); }
            case Z -> { return new Mino_Z(); }
            case S -> { return new Mino_S(); }
            case I -> { return new Mino_I(); } // I-piece
            case T -> { return new Mino_T(); }
            default -> throw new IllegalArgumentException("Unknown mino type: " + type);
        }
    }

    public enum MinoType {
        L, J, O, Z, S, I, T
    }
}