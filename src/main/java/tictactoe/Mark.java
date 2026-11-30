package tictactoe;

/** A player's mark on the board. */
public enum Mark {
    X,
    O;

    public Mark opponent() {
        return this == X ? O : X;
    }
}
