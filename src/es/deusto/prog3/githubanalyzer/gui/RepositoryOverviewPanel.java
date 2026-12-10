package es.deusto.prog3.githubanalyzer.gui;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/** Keeps all twelve metrics in the same three columns for every repository. */
final class RepositoryOverviewPanel extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 12;

    RepositoryOverviewPanel() {
        super(new GridLayout(0, 3, GAP, 4));
    }

    private int minimumContentWidth() {
        var insets = getInsets();
        // A stable, font-aware width: repository names and values cannot move columns.
        int columnWidth = getFontMetrics(getFont()).stringWidth("• Java churn (added+deleted): 000000000");
        return 3 * columnWidth + 2 * GAP + insets.left + insets.right;
    }

    @Override public Dimension getPreferredSize() {
        Dimension preferred = super.getPreferredSize();
        preferred.width = minimumContentWidth();
        return preferred;
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

    @Override public boolean getScrollableTracksViewportWidth() {
        return getParent() instanceof JViewport viewport && viewport.getWidth() >= minimumContentWidth();
    }

    @Override public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport viewport && viewport.getHeight() >= getPreferredSize().height;
    }

    @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return getFontMetrics(getFont()).getHeight() + 4;
    }

    @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        int extent = orientation == SwingConstants.HORIZONTAL ? visible.width : visible.height;
        return Math.max(getScrollableUnitIncrement(visible, orientation, direction), extent - 24);
    }
}
