package es.deusto.prog3.githubanalyzer.gui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import org.junit.jupiter.api.Test;
import es.deusto.prog3.githubanalyzer.gui.RepositoryStructureRenderer.Kind;

class RepositoryStructureRendererTest {
    @Test void classifiesRealFileNamesWithoutMistakingExtensionlessOrUnknownFiles() {
        Map<String, Kind> examples = Map.ofEntries(
                Map.entry("App.JAVA", Kind.JAVA), Map.entry("photo.JPEG", Kind.IMAGE),
                Map.entry("library.jar", Kind.JAR), Map.entry("README", Kind.DOCUMENTATION),
                Map.entry("LICENSE", Kind.DOCUMENTATION), Map.entry("page.html", Kind.DOCUMENTATION),
                Map.entry(".gitignore", Kind.CONFIG), Map.entry(".classpath", Kind.CONFIG),
                Map.entry("config.properties.example", Kind.CONFIG), Map.entry("workflow.yml", Kind.CONFIG),
                Map.entry("script.PY", Kind.CODE), Map.entry("build.bat", Kind.CODE),
                Map.entry("gradlew", Kind.CODE), Map.entry("export.csv", Kind.DATA),
                Map.entry("cache.sqlite-wal", Kind.DATA), Map.entry("sound.wav", Kind.MEDIA),
                Map.entry("video.mp4", Kind.MEDIA), Map.entry("java", Kind.GENERIC),
                Map.entry(".gitkeep", Kind.GENERIC), Map.entry("archive.zip", Kind.GENERIC),
                Map.entry("Main.java.bak", Kind.GENERIC));
        examples.forEach((name, expected) -> assertEquals(expected,
                RepositoryStructureRenderer.fileKind(name), name));
    }

    @Test void allGeneratedResourcesLoadAtTreeSizeWithTransparency() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Kind kind : Kind.values()) {
                var icon = kind.icon();
                assertNotNull(icon, kind.name());
                assertEquals(28, icon.getIconWidth(), kind.name());
                assertEquals(28, icon.getIconHeight(), kind.name());
                assertSame(icon, kind.icon(), "Scaled icons must be reused between tree cells");
                var rendered = new java.awt.image.BufferedImage(28, 28, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                var graphics = rendered.createGraphics();
                try { icon.paintIcon(null, graphics, 0, 0); }
                finally { graphics.dispose(); }
                assertEquals(0, rendered.getRGB(0, 0) >>> 24, kind.name());
                assertTrue((rendered.getRGB(14, 14) >>> 24) > 0, kind.name());
            }
        });
    }

    @Test void rendererSwitchesFolderStateAndFileIconWhileKeepingNamesLiteral() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var renderer = new RepositoryStructureRenderer();
            var tree = new JTree();
            var folder = new DefaultMutableTreeNode("folder.java", true);
            var label = (JLabel) renderer.getTreeCellRendererComponent(tree, folder, false, false, true, 0, false);
            assertSame(Kind.FOLDER_CLOSED.icon(), label.getIcon(), "An empty folder is still a folder");
            label = (JLabel) renderer.getTreeCellRendererComponent(tree, folder, true, true, false, 0, true);
            assertSame(Kind.FOLDER_OPEN.icon(), label.getIcon());
            var file = new DefaultMutableTreeNode("<html>App.java", false);
            label = (JLabel) renderer.getTreeCellRendererComponent(tree, file, false, false, true, 1, false);
            assertSame(Kind.JAVA.icon(), label.getIcon());
            assertEquals("<html>App.java", label.getText());
            assertNull(label.getClientProperty("html"), "Repository names must not be interpreted as HTML");
            var unknown = new DefaultMutableTreeNode("unknown", false);
            label = (JLabel) renderer.getTreeCellRendererComponent(tree, unknown, false, false, true, 2, false);
            assertSame(Kind.GENERIC.icon(), label.getIcon(), "Reused renderer must replace the previous file icon");
        });
    }
}
