package com.comp2042.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Domain model representing the player-controlled snake on the 2D grid.
 * Encapsulates head and body segment coordinates ({@link Cell}), per-segment movement directions
 * ({@link Direction}), border collision/wrapping rules, obstacle and self-collision detection,
 * and body growth upon eating coins.
 */
public class Snake {
    private boolean dead = false;
    private Cell head;
    private final ArrayList<Cell> body = new ArrayList<>();
    private final ArrayList<Direction> bodyDirs = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private final boolean noBorder;
    private final Obstacle obstacle;
    private Direction direction = Direction.LEFT;
    private int growthRate = 1;

    /**
     * Constructs a {@code Snake} centered on an {@code x}-by-{@code y} grid with a default growth rate of 1 segment per coin.
     *
     * @param x the grid width in cells
     * @param y the grid height in cells
     * @param noBorder {@code true} if the snake wraps around screen borders by default, {@code false} if borders are fatal
     * @param obstacle the obstacle manager used for collision checks
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this(x, y, noBorder, obstacle, 1);
    }

    /**
     * Constructs a {@code Snake} centered on an {@code x}-by-{@code y} grid with an explicit body growth rate.
     *
     * @param x the grid width in cells
     * @param y the grid height in cells
     * @param noBorder {@code true} if the snake wraps around screen borders by default, {@code false} if borders are fatal
     * @param obstacle the obstacle manager used for collision checks
     * @param growthRate the number of body segments added each time a coin is consumed
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle, int growthRate) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.growthRate = growthRate;
        this.head = new Cell(x / 2, y / 2);
        this.body.add(new Cell(x / 2 + 1, y / 2));
        this.bodyDirs.add(Direction.LEFT);
        this.gx = x;
        this.gy = y;
    }

    /**
     * Moves the snake's head one grid cell in the specified {@link Direction}, appends the previous head
     * position to the body, applies border wrapping or wall death, and checks for obstacle and self collisions.
     *
     * @param dir the {@link Direction} in which to move (ignored if {@code null})
     */
    public void move(Direction dir) {
        if (dir == null) {
            return;
        }
        Cell prevHead = head;
        this.direction = dir;
        head = head.translate(dir);

        if (borderControl()) {
            if (!ignoreBorders && !noBorder) {
                head = prevHead;
                dead = true;
            } else {
                int wrappedX = (head.x() + gx) % gx;
                int wrappedY = (head.y() + gy) % gy;
                head = new Cell(wrappedX, wrappedY);
            }
        }

        body.add(prevHead);
        bodyDirs.add(direction);

        if (!dead && obstacle.getObstacles().contains(head)) {
            head = prevHead;
            dead = true;
        }

        if (body.size() > 1 && body.subList(1, body.size()).contains(head)) {
            dead = true;
        }
    }

    /**
     * Returns the recorded movement {@link Direction} for the body segment at {@code index}
     * (clamped to valid bounds if out of range).
     *
     * @param index the body segment index (where {@code 0} is the tail)
     * @return the {@link Direction} associated with that segment
     */
    public Direction getSegmentDirection(int index) {
        if (bodyDirs.isEmpty()) {
            return direction;
        }
        if (index < 0) {
            return bodyDirs.get(0);
        }
        if (index >= bodyDirs.size()) {
            return bodyDirs.get(bodyDirs.size() - 1);
        }
        return bodyDirs.get(index);
    }

    /**
     * Returns the sprite rotation angle in degrees for the tail segment ({@code index == 0}).
     *
     * @return tail rotation angle in degrees
     */
    public int getTailDir() {
        return getSegmentDirection(0).getAngle();
    }

    /**
     * Returns the straight body sprite rotation angle in degrees for the segment at {@code bodyCount}.
     *
     * @param bodyCount the body segment index
     * @return straight body sprite rotation angle ({@code 0} or {@code 270})
     */
    public int getBodyDir(int bodyCount) {
        if (bodyCount < 0 || bodyCount >= bodyDirs.size()) {
            return 0;
        }
        return bodyDirs.get(bodyCount).getBodyAngle();
    }

    /**
     * Checks whether the snake's head has reached the coin's cell, advancing the tail
     * (removing the trailing segment) if no coin was eaten or growing extra segments
     * when {@code growthRate > 1}.
     *
     * @param coin the active coin on the board
     * @return true if the coin was consumed, false otherwise
     */
    public boolean resolveCoinConsumption(Coin coin) {
        boolean ate = head.equals(coin.getPos());
        if (!ate) {
            body.remove(0);
            if (!bodyDirs.isEmpty()) {
                bodyDirs.remove(0);
            }
        } else if (growthRate > 1) {
            Direction tailDirection = getSegmentDirection(0);
            Cell tailCell = body.get(0);
            for (int i = 1; i < growthRate; i++) {
                body.add(0, tailCell);
                bodyDirs.add(0, tailDirection);
            }
        }
        return ate;
    }

    /**
     * Resets the snake's head to the center spawn block while stacking all existing
     * body segments onto the initial tail block so they uncoil as the snake moves.
     *
     * @param x grid width
     * @param y grid height
     */
    public void resetPosition(int x, int y) {
        int preservedSize = Math.max(1, body.size());
        head = new Cell(x / 2, y / 2);
        body.clear();
        bodyDirs.clear();
        Cell spawnTail = new Cell(x / 2 + 1, y / 2);
        for (int i = 0; i < preservedSize; i++) {
            body.add(spawnTail);
            bodyDirs.add(Direction.LEFT);
        }
        dead = false;
        direction = Direction.LEFT;
    }

    /**
     * Returns the number of body segments added each time the snake consumes a coin.
     *
     * @return current growth rate in segments
     */
    public int getGrowthRate() {
        return growthRate;
    }

    /**
     * Sets the number of body segments added each time the snake consumes a coin.
     *
     * @param growthRate new growth rate in segments
     */
    public void setGrowthRate(int growthRate) {
        this.growthRate = growthRate;
    }

    /**
     * Checks whether the snake's head has stepped outside the grid boundaries {@code [0, gx) x [0, gy)}.
     *
     * @return {@code true} if the head is outside the grid bounds, {@code false} otherwise
     */
    private boolean borderControl() {
        return head.x() < 0 || head.y() < 0 || head.x() >= gx || head.y() >= gy;
    }

    /**
     * Checks whether the snake's head currently overlaps any cell in its body list.
     *
     * @return {@code true} if the head position is contained in {@code body}, {@code false} otherwise
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Returns an unmodifiable view of the snake's body segment cells (ordered from tail at index 0 toward the head).
     *
     * @return unmodifiable list of body {@link Cell} coordinates
     */
    public List<Cell> getBody() {
        return Collections.unmodifiableList(body);
    }

    /**
     * Returns the current grid cell occupied by the snake's head.
     *
     * @return the head {@link Cell} coordinate
     */
    public Cell getHead() {
        return head;
    }

    /**
     * Returns whether the snake has died from a wall, obstacle, or self-collision.
     *
     * @return {@code true} if the snake is dead, {@code false} otherwise
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * Enables or disables temporary border wrap-around (triggered by consuming a {@link BlueCoin}).
     *
     * @param ign {@code true} to allow passing through walls, {@code false} to revert to mode default
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * Returns the sprite rotation angle in degrees for the snake's head based on its current movement direction.
     *
     * @return head rotation angle in degrees
     */
    public int getSnakeDir() {
        return direction.getAngle();
    }
}
