package es.deusto.prog3.githubanalyzer.gui;

import java.awt.Component;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Locale;
import java.util.Set;

import javax.swing.ImageIcon;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;

/** File categories and folder state for the saved repository contents. */
final class RepositoryStructureRenderer extends DefaultTreeCellRenderer {
    private static final long serialVersionUID = 1L;
    static final int ICON_SIZE = 28;

    enum Kind {
        JAVA("repo-file-java.png"), IMAGE("repo-file-image.png"),
        JAR("repo-file-jar.png"), DOCUMENTATION("repo-file-documentation.png"),
        CONFIG("repo-file-config.png"), CODE("repo-file-code.png"),
        DATA("repo-file-data.png"), MEDIA("repo-file-media.png"),
        GENERIC("repo-file-generic.png"),
        FOLDER_CLOSED("repo-folder-closed.png"), FOLDER_OPEN("repo-folder-open.png");

        private final String file;
        private ImageIcon icon;

        Kind(String file) { this.file = file; }

        ImageIcon icon() {
            if (icon == null) {
                ImageIcon original = MainWindow.loadIcon(file);
                if (original != null) {
                    BufferedImage scaled = new BufferedImage(ICON_SIZE, ICON_SIZE, BufferedImage.TYPE_INT_ARGB);
                    var graphics = scaled.createGraphics();
                    try {
                        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                        graphics.drawImage(original.getImage(), 0, 0, ICON_SIZE, ICON_SIZE, null);
                    } finally {
                        graphics.dispose();
                        original.getImage().flush();
                    }
                    icon = new ImageIcon(scaled);
                }
            }
            return icon;
        }
    }

    private static final Set<String> DOCUMENT_NAMES = Set.of(
            "readme", "license", "licence", "copying", "notice", "authors", "changelog", "contributing");
    private static final Set<String> CONFIG_NAMES = Set.of(
            ".gitignore", ".gitattributes", ".gitmodules", ".mailmap", ".classpath", ".project", ".editorconfig");
    private static final Set<String> CODE_NAMES = Set.of("gradlew", "mvnw", "makefile", "dockerfile");

    RepositoryStructureRenderer() {
        putClientProperty("html.disable", Boolean.TRUE);
        setIconTextGap(6);
    }

    static Kind fileKind(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (DOCUMENT_NAMES.contains(lower))
            return Kind.DOCUMENTATION;
        if (CONFIG_NAMES.contains(lower))
            return Kind.CONFIG;
        if (CODE_NAMES.contains(lower))
            return Kind.CODE;
        int dot = lower.lastIndexOf('.');
        if (dot <= 0)
            return Kind.GENERIC;
        String extension = lower.substring(dot + 1);
        return switch (extension) {
            case "java" -> Kind.JAVA;
            case "png", "jpg", "jpeg", "gif", "svg", "ico", "icns", "bmp", "webp" -> Kind.IMAGE;
            case "jar" -> Kind.JAR;
            case "md", "markdown", "txt", "pdf", "rst", "adoc", "html", "htm" -> Kind.DOCUMENTATION;
            case "properties", "json", "xml", "yml", "yaml", "toml", "ini", "cfg", "conf", "iml", "example" -> Kind.CONFIG;
            case "py", "sh", "bash", "zsh", "bat", "cmd", "ps1", "command", "js", "ts", "css", "sql", "gradle", "kts" -> Kind.CODE;
            case "csv", "tsv", "db", "sqlite", "sqlite3", "sqlite-shm", "sqlite-wal", "db-shm", "db-wal" -> Kind.DATA;
            case "wav", "mp3", "ogg", "flac", "mp4", "mov", "webm", "avi" -> Kind.MEDIA;
            default -> Kind.GENERIC;
        };
    }

    @Override public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected,
            boolean expanded, boolean leaf, int row, boolean focused) {
        super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, focused);
        if (value instanceof DefaultMutableTreeNode node) {
            Kind kind = node.getAllowsChildren()
                    ? (expanded ? Kind.FOLDER_OPEN : Kind.FOLDER_CLOSED)
                    : fileKind(String.valueOf(node.getUserObject()));
            ImageIcon icon = kind.icon();
            // Retain the native Swing icon if a resource is unavailable.
            if (icon != null)
                setIcon(icon);
        }
        return this;
    }
}
