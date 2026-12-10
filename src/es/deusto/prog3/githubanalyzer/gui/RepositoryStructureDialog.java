package es.deusto.prog3.githubanalyzer.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

import es.deusto.prog3.githubanalyzer.GitHubDataLoader;
import es.deusto.prog3.githubanalyzer.domain.RepositorySnapshot;

/** Browses the saved default-branch file inventory without contacting GitHub. */
final class RepositoryStructureDialog {
    private RepositoryStructureDialog() { }

    static DefaultTreeModel model(RepositorySnapshot snapshot) {
        var root = new DefaultMutableTreeNode(snapshot.name(), true);
        Map<String, DefaultMutableTreeNode> folders = new HashMap<>();
        folders.put("", root);
        for (var file : snapshot.sourceFiles()) {
            if (Thread.currentThread().isInterrupted())
                throw new java.util.concurrent.CancellationException();
            String[] parts = file.path().split("/");
            String path = "";
            var parent = root;
            for (int i = 0; i < parts.length - 1; i++) {
                path = path.isEmpty() ? parts[i] : path + "/" + parts[i];
                var folder = folders.get(path);
                if (folder == null) {
                    folder = new DefaultMutableTreeNode(parts[i], true);
                    folders.put(path, folder);
                    parent.add(folder);
                }
                parent = folder;
            }
            parent.add(new DefaultMutableTreeNode(parts[parts.length - 1], false));
        }
        Comparator<DefaultMutableTreeNode> order = Comparator
                .comparing((DefaultMutableTreeNode node) -> !node.getAllowsChildren())
                .thenComparing(node -> node.getUserObject().toString(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(node -> node.getUserObject().toString());
        for (var folder : folders.values()) {
            var children = new java.util.ArrayList<DefaultMutableTreeNode>();
            for (int i = 0; i < folder.getChildCount(); i++)
                children.add((DefaultMutableTreeNode) folder.getChildAt(i));
            children.sort(order);
            folder.removeAllChildren();
            children.forEach(folder::add);
        }
        return new DefaultTreeModel(root, true);
    }

    static void show(JFrame owner, String url) {
        JDialog dialog = new JDialog(owner, "Repository structure", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JLabel status = new JLabel("Loading saved repository structure…");
        status.putClientProperty("html.disable", Boolean.TRUE);
        status.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JTree tree = new JTree(new DefaultTreeModel(new DefaultMutableTreeNode("Loading…")));
        tree.setShowsRootHandles(true);
        tree.setCellRenderer(new RepositoryStructureRenderer());
        tree.setRowHeight(RepositoryStructureRenderer.ICON_SIZE + 4);
        JScrollPane scroll = new JScrollPane(tree);
        scroll.setPreferredSize(new Dimension(620, 480));
        JButton close = new JButton("Close");
        close.addActionListener(event -> dialog.dispose());
        JPanel actions = new JPanel();
        actions.add(close);
        dialog.add(status, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(close);
        dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        SwingWorker<DefaultTreeModel, Void> worker = new SwingWorker<>() {
            private RepositorySnapshot snapshot;

            @Override protected DefaultTreeModel doInBackground() {
                snapshot = GitHubDataLoader.getInstance().requireRawData(url);
                return model(snapshot);
            }

            @Override protected void done() {
                if (!dialog.isDisplayable() || isCancelled())
                    return;
                try {
                    tree.setModel(get());
                    tree.expandRow(0);
                    dialog.setTitle("Repository structure [" + snapshot.defaultBranch() + "]");
                    status.setText("Saved default branch [" + snapshot.defaultBranch() + "]: "
                            + snapshot.sourceFiles().size() + " files"
                            + (snapshot.sourceFiles().isEmpty() ? " — empty repository" : ""));
                } catch (Exception ex) {
                    tree.setModel(new DefaultTreeModel(new DefaultMutableTreeNode("Unavailable")));
                    status.setText("Structure unavailable. Download this repository again from GitHub.");
                }
            }
        };
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) { worker.cancel(true); }
        });
        DialogSizing.packWithinScreen(dialog, owner);
        worker.execute();
        dialog.setVisible(true);
    }
}
