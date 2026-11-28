package com.comp2042.model;

/**
 * Type-safe enumeration representing the four cardinal movement directions of
 * the snake.
 * Encapsulates grid translation deltas, sprite rotation angles,
 * opposite-direction checks,
 * and corner turn sprite angles.
 */
public enum Direction {
    /** Upward movement (north: {@code dx = 0, dy = -1}, rotation {@code 0}°). */
    UP(0, -1, 0),
    /** Downward movement (south: {@code dx = 0, dy = 1}, rotation {@code 180}°). */
    DOWN(0, 1, 180),
    /** Leftward movement (west: {@code dx = -1, dy = 0}, rotation {@code 270}°). */
    LEFT(-1, 0, 270),
    /** Rightward movement (east: {@code dx = 1, dy = 0}, rotation {@code 90}°). */
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int angle;

    /**
     * Constructs a cardinal direction with its grid deltas and sprite rotation angle.
     *
     * @param dx horizontal grid step ({@code -1}, {@code 0}, or {@code 1})
     * @param dy vertical grid step ({@code -1}, {@code 0}, or {@code 1})
     * @param angle head/tail sprite rotation angle in degrees
     */
    Direction(int dx, int dy, int angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    /**
     * Returns the horizontal column delta for one step in this direction.
     *
     * @return horizontal step delta ({@code -1}, {@code 0}, or {@code 1})
     */
    public int getDx() {
        return dx;
    }

    /**
     * Returns the vertical row delta for one step in this direction.
     *
     * @return vertical step delta ({@code -1}, {@code 0}, or {@code 1})
     */
    public int getDy() {
        return dy;
    }

    /**
     * Returns the sprite rotation angle in degrees for the snake's head or tail facing this direction.
     *
     * @return rotation angle in degrees ({@code 0}, {@code 90}, {@code 180}, or {@code 270})
     */
    public int getAngle() {
        return angle;
    }

    /**
     * Returns the straight body sprite rotation angle (270 for horizontal, 0 for
     * vertical).
     *
     * @return body sprite rotation angle in degrees ({@code 270} or {@code 0})
     */
    public int getBodyAngle() {
        return (this == LEFT || this == RIGHT) ? 270 : 0;
    }

    /**
     * Checks whether the specified direction is the 180-degree opposite of this
     * direction.
     *
     * @param other the direction to compare against
     * @return true if {@code other} is directly opposite to this direction
     */
    public boolean isOpposite(Direction other) {
        if (other == null) {
            return false;
        }
        return this.dx + other.dx == 0 && this.dy + other.dy == 0;
    }

    /**
     * Computes the rotation angle (in degrees) for the corner turn sprite when
     * transitioning
     * from {@code incoming} direction into {@code outgoing} direction.
     *
     * @param incoming the direction entering the corner tile
     * @param outgoing the direction exiting the corner tile
     * @return rotation angle in degrees (90, 180, 270, or 360)
     */
    public static int getCornerRotation(Direction incoming, Direction outgoing) {
        if ((incoming == LEFT && outgoing == UP) || (incoming == DOWN && outgoing == RIGHT)) {
            return 180;
        } else if ((incoming == LEFT && outgoing == DOWN) || (incoming == UP && outgoing == RIGHT)) {
            return 270;
        } else if ((incoming == RIGHT && outgoing == UP) || (incoming == DOWN && outgoing == LEFT)) {
            return 90;
        } else if ((incoming == UP && outgoing == LEFT) || (incoming == RIGHT && outgoing == DOWN)) {
            return 360;
        }
        return 0;
    }
}
