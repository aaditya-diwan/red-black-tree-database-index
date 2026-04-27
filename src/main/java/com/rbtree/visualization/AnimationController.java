package com.rbtree.visualization;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controls animations for the Red-Black Tree visualization.
 * Uses {@link javax.swing.Timer} to create flashing / highlight effects on tree nodes.
 *
 * Animations available:
 *   - animateInsert: flashes the newly inserted node several times
 *   - animateDelete: flashes the node about to be deleted
 *   - highlightNode: highlights a node temporarily, then restores normal rendering
 */
public class AnimationController {

    /** Duration of each flash cycle in milliseconds. */
    private static final int FLASH_INTERVAL_MS = 150;

    /** Number of times to flash during insert/delete animations. */
    private static final int FLASH_COUNT = 6;

    /** Duration for a simple highlight in milliseconds. */
    private static final int HIGHLIGHT_DURATION_MS = 800;

    private final TreePanel treePanel;
    private Timer activeTimer;

    /**
     * Constructs an AnimationController for the given TreePanel.
     *
     * @param treePanel the panel to animate
     */
    public AnimationController(TreePanel treePanel) {
        this.treePanel = treePanel;
    }

    /**
     * Animates the insertion of a node with the given key by flashing it.
     *
     * @param key the key of the newly inserted node
     */
    public void animateInsert(Integer key) {
        stopCurrentAnimation();
        flash(key, FLASH_COUNT);
    }

    /**
     * Animates the deletion of a node with the given key by flashing it.
     *
     * @param key the key of the node to be deleted
     */
    public void animateDelete(Integer key) {
        stopCurrentAnimation();
        flash(key, FLASH_COUNT);
    }

    /**
     * Highlights the node with the given key temporarily, then restores normal rendering.
     *
     * @param key the key of the node to highlight
     */
    public void highlightNode(Integer key) {
        stopCurrentAnimation();

        treePanel.setHighlightedKey(key);

        activeTimer = new Timer(HIGHLIGHT_DURATION_MS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                treePanel.setHighlightedKey(null);
                ((Timer) e.getSource()).stop();
                activeTimer = null;
            }
        });
        activeTimer.setRepeats(false);
        activeTimer.start();
    }

    /**
     * Flashes the given node a specified number of times by toggling its highlight state.
     *
     * @param key        the node key to flash
     * @param flashCount the number of flash cycles (each cycle = on + off)
     */
    private void flash(Integer key, int flashCount) {
        final int[] remaining = {flashCount * 2}; // on/off pairs

        activeTimer = new Timer(FLASH_INTERVAL_MS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                remaining[0]--;

                if (remaining[0] % 2 == 0) {
                    treePanel.setHighlightedKey(key);
                } else {
                    treePanel.setHighlightedKey(null);
                }

                if (remaining[0] <= 0) {
                    ((Timer) e.getSource()).stop();
                    treePanel.setHighlightedKey(null);
                    activeTimer = null;
                }
            }
        });
        activeTimer.setRepeats(true);
        activeTimer.start();
    }

    /**
     * Stops any currently running animation immediately.
     */
    public void stopCurrentAnimation() {
        if (activeTimer != null && activeTimer.isRunning()) {
            activeTimer.stop();
            activeTimer = null;
        }
        treePanel.setHighlightedKey(null);
    }

    /**
     * Returns true if an animation is currently running.
     */
    public boolean isAnimating() {
        return activeTimer != null && activeTimer.isRunning();
    }
}
