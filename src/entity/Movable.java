package entity;

import logic.Direction;
import logic.Maze;

/**
 * Kontrak untuk entitas yang bisa bergerak.
 */
public interface Movable {
    /**
     * @return true jika gerakan berhasil, false jika terhalang dinding
     */
    boolean move(Direction d, Maze maze);
}