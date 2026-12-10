package es.deusto.prog3.githubanalyzer.gui;

import static org.junit.jupiter.api.Assertions.*;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import org.junit.jupiter.api.Test;

class RepositoryOverviewPanelTest {
    private RepositoryOverviewPanel panel() {
        var panel = new RepositoryOverviewPanel();
        panel.setBorder(new TitledBorder("Repository overview"));
        for (int i = 0; i < 12; i++)
            panel.add(new JLabel("Metric " + i));
        return panel;
    }

    private void layout(JScrollPane scroll, int width) {
        scroll.setSize(width, 210);
        scroll.doLayout();
        scroll.getViewport().doLayout();
        scroll.getViewport().getView().doLayout();
    }

    @Test void longerRepositoryNamesAndValuesNeverChangeColumnPositions() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = panel();
            var scroll = new JScrollPane(panel);
            layout(scroll, Math.max(1000, panel.getPreferredSize().width + 50));
            List<Rectangle> positions = new ArrayList<>();
            for (var component : panel.getComponents())
                positions.add(component.getBounds());
            assertEquals(positions.get(0).y, positions.get(2).y);
            assertEquals(positions.get(0).x, positions.get(3).x);
            assertTrue(positions.get(3).y > positions.get(0).y);
            ((JLabel) panel.getComponent(11)).setText("• owner/" + "very-long-project-name-".repeat(15));
            ((JLabel) panel.getComponent(3)).setText("• Java LOC [feature/" + "branch-".repeat(15) + "]: 123456789");
            layout(scroll, scroll.getWidth());
            for (int i = 0; i < 12; i++)
                assertEquals(positions.get(i), panel.getComponent(i).getBounds(), "Metric " + i + " moved");
        });
    }

    @Test void narrowViewportScrollsHorizontallyAndKeepsThreeColumns() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = panel();
            var scroll = new JScrollPane(panel);
            layout(scroll, 420);
            layout(scroll, 420);
            assertFalse(panel.getScrollableTracksViewportWidth());
            assertTrue(scroll.getHorizontalScrollBar().isVisible());
            assertTrue(panel.getWidth() > scroll.getViewport().getWidth());
            assertEquals(panel.getComponent(0).getY(), panel.getComponent(2).getY());
            assertEquals(panel.getComponent(0).getX(), panel.getComponent(3).getX());
            assertTrue(panel.getComponent(0).getX() < panel.getComponent(1).getX());
            assertTrue(panel.getComponent(1).getX() < panel.getComponent(2).getX());
            assertTrue(panel.getComponent(2).getX() >= scroll.getViewport().getWidth());
        });
    }
}
