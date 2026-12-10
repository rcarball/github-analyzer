package es.deusto.prog3.githubanalyzer.gui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import javax.swing.tree.DefaultMutableTreeNode;
import org.junit.jupiter.api.Test;
import es.deusto.prog3.githubanalyzer.domain.RepositorySnapshot;
import es.deusto.prog3.githubanalyzer.domain.RepositorySnapshot.SourceFile;

class RepositoryStructureDialogTest {
    private RepositorySnapshot snapshot(List<SourceFile> files) {
        return new RepositorySnapshot(1, "https://github.com/example/project", "project", 1, 1, 1,
                true, "main", Map.of(), List.of(), files);
    }

    @Test void buildsSharedFoldersAndKeepsExtensionlessAndHiddenFiles() {
        var model = RepositoryStructureDialog.model(snapshot(List.of(
                new SourceFile("README.md", null), new SourceFile("src/z/B.java", ""),
                new SourceFile("LICENSE", null), new SourceFile("src/A.java", ""),
                new SourceFile(".github/workflows/ci.yml", null), new SourceFile("src/z/a.txt", null))));
        var root = (DefaultMutableTreeNode) model.getRoot();
        assertEquals("project", root.toString());
        assertEquals(4, root.getChildCount());
        assertEquals(".github", root.getChildAt(0).toString());
        var src = (DefaultMutableTreeNode) root.getChildAt(1);
        assertEquals("src", src.toString());
        assertEquals(2, src.getChildCount());
        var z = (DefaultMutableTreeNode) src.getChildAt(0);
        assertEquals("z", z.toString());
        assertEquals("a.txt", z.getChildAt(0).toString());
        assertEquals("B.java", z.getChildAt(1).toString());
        assertEquals("A.java", src.getChildAt(1).toString());
        assertEquals("LICENSE", root.getChildAt(2).toString());
        assertEquals("README.md", root.getChildAt(3).toString());
        assertFalse(model.isLeaf(src));
        assertTrue(model.isLeaf(src.getChildAt(1)));
    }

    @Test void emptyRepositoryHasNoInventedFiles() {
        var model = RepositoryStructureDialog.model(snapshot(List.of()));
        assertEquals(0, model.getChildCount(model.getRoot()));
    }
}
