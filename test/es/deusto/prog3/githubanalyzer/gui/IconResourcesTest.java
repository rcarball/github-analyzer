package es.deusto.prog3.githubanalyzer.gui;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.MediaTracker;
import java.util.LinkedHashMap;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** One runtime resource check; renderer tests cover which icon is displayed. */
class IconResourcesTest {
    @Test void contributionAndContentIconsLoadAtTheDocumentedSize() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var icons = new LinkedHashMap<String, ImageIcon>();
            for (var badge : MainWindow.ContributionBadge.values())
                icons.put("Contribution: " + badge.name(), badge.icon());
            for (var flag : MainWindow.AlertFlag.values())
                icons.put("Alert: " + flag.name(), flag.icon());
            for (var kind : RepositoryStructureRenderer.Kind.values())
                icons.put("Content: " + kind.name(), kind.icon());
            icons.forEach((name, icon) -> {
                assertNotNull(icon, name);
                assertEquals(MediaTracker.COMPLETE, icon.getImageLoadStatus(), name);
                assertEquals(28, icon.getIconWidth(), name);
                assertEquals(28, icon.getIconHeight(), name);
            });
        });
    }
}
