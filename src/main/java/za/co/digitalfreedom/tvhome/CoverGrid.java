package za.co.digitalfreedom.tvhome;

final class CoverGrid {
    static final int COLUMNS = 4;
    static final int SIZE = 2 * COLUMNS;

    static int horizontal(int index, int direction, int count) {
        int col = index % COLUMNS;
        if (direction > 0 && col == COLUMNS - 1) {
            if ((index / SIZE + 1) * SIZE >= count) return index;
            return Math.min(index + COLUMNS + 1, count - 1);
        }
        if (direction < 0 && col == 0) return index < SIZE ? index : index - COLUMNS - 1;
        return Math.min(index + direction, count - 1);
    }

    private CoverGrid() {}
}
