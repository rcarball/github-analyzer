// AI-GENERATED TEST CASES
package es.deusto.prog3.githubanalyzer.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import org.kohsuke.github.GHBranch;
import org.kohsuke.github.GHRepository;

import es.deusto.prog3.githubanalyzer.GitHubDataLoader;
import es.deusto.prog3.githubanalyzer.domain.RepoStats;
import es.deusto.prog3.githubanalyzer.persistence.Configurator;
import es.deusto.prog3.githubanalyzer.persistence.RawDataStore;

/** Optional real-window regression check. Run only in a fresh isolated working directory. */
public final class DownloadDialogDesktopCheck {
	private static final String SAVED = "https://github.com/fixture/saved";
	private static final String PENDING = "https://github.com/fixture/pending";

	private static void check(boolean condition, String message) {
		if (!condition)
			throw new AssertionError(message);
	}

	private static Object field(Object owner, String name) throws Exception {
		Field field = MainWindow.class.getDeclaredField(name);
		field.setAccessible(true);
		return field.get(owner);
	}

	private static <T> T find(Component component, Class<T> type) {
		if (type.isInstance(component))
			return type.cast(component);
		if (component instanceof Container container)
			for (Component child : container.getComponents()) {
				T found = find(child, type);
				if (found != null)
					return found;
			}
		return null;
	}

	private static void checkInside(Component component, Container content) {
		check(component != null && component.getWidth() > 0 && component.getHeight() > 0,
				"Expected a laid-out component");
		var bounds = SwingUtilities.convertRectangle(component.getParent(), component.getBounds(), content);
		check(component.isShowing() && new java.awt.Rectangle(content.getSize()).contains(bounds),
				"Component must fit inside the resized content: " + component.getClass().getSimpleName());
	}

	private static void checkCompactMainWindow(MainWindow window) throws Exception {
		window.validate();
		Container content = window.getContentPane();
		check(!(content instanceof JScrollPane), "The main window should not scroll as a whole");
		Component commits = (Component) field(window, "lblCommits");
		Component external = (Component) field(window, "lblExternalRefs");
		check(((javax.swing.JLabel) external).getText().contains("[trunk]"),
				"External references must identify the actual saved default branch");
		check(((javax.swing.JLabel) field(window, "lblCodeLines")).getText().contains("[trunk]"),
				"Java LOC must identify the actual saved default branch");
		check(((javax.swing.border.TitledBorder) ((javax.swing.JComponent) commits.getParent()).getBorder()).getTitle()
				.equals("Repository overview"), "Overview title must stay concise");
		check(((java.awt.GridLayout) commits.getParent().getLayout()).getColumns() == 3,
				"Overview must always use three columns");
		Component created = (Component) field(window, "lblCreationDate");
		Component teamSize = (Component) field(window, "lblTeamSize");
		check(commits.getY() == created.getY() && commits.getY() == teamSize.getY()
				&& commits.getX() < created.getX() && created.getX() < teamSize.getX(),
				"The first row must keep its three metric positions");
		check(external.getWidth() >= external.getPreferredSize().width, "Overview labels must fit their columns");
		for (String name : List.of("btnUniversity", "btnConfig", "btnRefresh", "lblStatus", "lblExternalRefs"))
			checkInside((Component) field(window, name), content);
		checkHeader(window);
		for (String name : List.of("jTreeRepos", "jTableUserStats")) {
			Component view = (Component) field(window, name);
			checkInside(SwingUtilities.getAncestorOfClass(JScrollPane.class, view), content);
		}
		Component people = SwingUtilities.getAncestorOfClass(JScrollPane.class,
				(Component) field(window, "jTableUserStats"));
		Component peoplePanel = people.getParent();
		Component overview = SwingUtilities.getAncestorOfClass(JScrollPane.class, commits);
		check(((JScrollPane) overview).getViewport().getWidth() < 600, "Expected a compact overview viewport");
		check(((JScrollPane) overview).getHorizontalScrollBar().isVisible(),
				"Compact overview must scroll horizontally instead of changing column count");
		int height = peoplePanel.getParent().getHeight();
		check(Math.abs(overview.getHeight() - height * .3) < 2,
				"Repository overview must receive 30 percent of the analysis area");
		check(Math.abs(peoplePanel.getHeight() - height * .7) < 2,
				"People panel must receive 70 percent of the analysis area");
		checkInside((Component) field(window, "btnStructure"), content);
	}

	private static void checkHeader(MainWindow window) throws Exception {
		window.validate();
		for (String name : List.of("btnUniversity", "btnConfig", "btnAuthorship", "btnRefreshPending", "btnRefresh"))
			checkInside((Component) field(window, name), window.getContentPane());
		javax.swing.JButton university = (javax.swing.JButton) field(window, "btnUniversity");
		Component actions = ((Component) field(window, "btnRefresh")).getParent();
		check(university.getIcon() != null, "The university logo must load from local resources");
		check(university.getIcon().getIconWidth() == 32 && university.getIcon().getIconHeight() == 32,
				"The university logo must use the toolbar icon size");
		check(university.getText().contains("Universidad de Deusto")
				&& university.getText().contains("Deustuko Unibertsitatea"), "Both university names must be visible");
		check(university.getParent() == actions.getParent()
				&& university.getX() + university.getWidth() <= actions.getX(),
				"University branding must share the toolbar row without overlapping actions");
		check(university.getHeight() <= actions.getPreferredSize().height,
				"University branding must not add height above the repository tree");
		java.awt.Rectangle actionArea = new java.awt.Rectangle(actions.getSize());
		List<String> names = List.of("btnRefreshPending", "btnRefresh", "btnAuthorship", "btnConfig");
		List<String> tooltips = List.of("Refresh pending", "Refresh all from GitHub", "Manage authorship", "Configuration");
		for (int i = 0; i < names.size(); i++) {
			String name = names.get(i);
			javax.swing.JButton button = (javax.swing.JButton) field(window, name);
			check(actionArea.contains(button.getBounds()),
					"Every toolbar action must fit in the same row: " + name);
			check(((java.awt.Container) actions).getComponent(i) == button,
					"Toolbar actions must follow the documented order: " + name);
			check(button.getText().isEmpty(), "Toolbar actions must remain icon-only: " + name);
			check(button.getIcon() != null && button.getIcon().getIconWidth() == 32
					&& button.getIcon().getIconHeight() == 32, "Toolbar icons must be 32 by 32 pixels: " + name);
			check(tooltips.get(i).equals(button.getToolTipText()), "Toolbar tooltips must describe each action: " + name);
		}
	}

	private static GHRepository completeRepository() {
		return new GHRepository() {
			@Override public String getName() { return "saved"; }
			@Override public String getFullName() { return "fixture/saved"; }
			@Override public Map<String, GHBranch> getBranches() { return Map.of(); }
			@Override public Date getCreatedAt() { return new Date(1); }
			@Override public Date getPushedAt() { return new Date(1); }
			@Override public int getSize() { return 0; }
			@Override public String getDefaultBranch() { return "main"; }
			@Override public boolean isPrivate() { return false; }
		};
	}

	private static void checkStructureDialog(MainWindow owner) throws Exception {
		var snapshot = new es.deusto.prog3.githubanalyzer.domain.RepositorySnapshot(1, SAVED, "saved",
				1, 1, 1, true, "main", Map.of(), List.of(), List.of(
						new es.deusto.prog3.githubanalyzer.domain.RepositorySnapshot.SourceFile("README.md", null),
						new es.deusto.prog3.githubanalyzer.domain.RepositorySnapshot.SourceFile("src/App.java", "")));
		new RawDataStore(Configurator.getInstance().getRawDataDirectory()).save(snapshot);
		SwingUtilities.invokeAndWait(() -> {
			AtomicReference<Throwable> problem = new AtomicReference<>();
			java.util.concurrent.atomic.AtomicBoolean loaded = new java.util.concurrent.atomic.AtomicBoolean();
			long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(10);
			Timer inspect = new Timer(40, null);
			inspect.addActionListener(event -> {
				for (Window window : Window.getWindows()) {
					if (!(window instanceof JDialog dialog) || !dialog.isShowing()
							|| !dialog.getTitle().startsWith("Repository structure"))
						continue;
					try {
						if (!dialog.getTitle().equals("Repository structure [main]")) {
							check(System.nanoTime() < deadline, "Saved structure must load without network access");
							return;
						}
						var tree = find(dialog, javax.swing.JTree.class);
						check(tree.getCellRenderer() instanceof RepositoryStructureRenderer,
								"Structure tree must use the generated file and folder icons");
						check(tree.getRowHeight() >= RepositoryStructureRenderer.ICON_SIZE,
								"Tree rows must fit the generated icons");
						check(tree.getModel().getChildCount(tree.getModel().getRoot()) == 2,
								"Structure must contain the saved root folder and file");
						dialog.setSize(400, 300);
						dialog.validate();
						checkInside(find(dialog, JScrollPane.class), dialog.getContentPane());
						loaded.set(true);
					} catch (Throwable ex) {
						problem.set(ex);
					} finally {
						if (loaded.get() || problem.get() != null) {
							inspect.stop();
							dialog.dispose();
						}
					}
				}
			});
			inspect.start();
			try { RepositoryStructureDialog.show(owner, SAVED); }
			finally { inspect.stop(); }
			if (problem.get() != null)
				throw new AssertionError("Repository structure dialog failed", problem.get());
			check(loaded.get(), "Structure dialog must show the saved default branch");
		});
	}

	public static void main(String[] args) {
		int result = 0;
		try {
			runChecks();
			ApplicationExitDesktopCheck.runChecks();
		} catch (Throwable failure) {
			failure.printStackTrace();
			result = 1;
		}
		// A failed graphical check must also return an exit code to the launcher.
		System.exit(result);
	}

	private static void runChecks() throws Exception {
		Path directory = Path.of("").toAbsolutePath();
		String isolated = System.getProperty("githubanalyzer.desktop.fixture.directory");
		check(isolated != null && directory.toRealPath().equals(Path.of(isolated).toRealPath()), "Use an isolated fixture directory");
		check(!Files.exists(directory.resolve("resources")), "Fixture directory must be fresh");
		Files.createDirectories(directory.resolve("resources"));
		Path config = directory.resolve("resources/config.properties");
		Files.writeString(config, "github.user=\ngithub.token=\n");
		Files.writeString(directory.resolve("resources/repositories.txt"), SAVED + "\n" + PENDING + "\n");
		GitHubDataLoader loader = GitHubDataLoader.getInstance();
		loader.reloadRepositories();
		AtomicInteger exits = new AtomicInteger();
		AtomicReference<MainWindow> main = new AtomicReference<>();
		AtomicReference<Throwable> failure = new AtomicReference<>();
		try {
			SwingUtilities.invokeAndWait(() -> {
				RepoStats saved = new RepoStats();
				saved.setUrl(SAVED); saved.setName("saved"); saved.setAnalysisComplete(true);
				saved.setDefaultBranch("trunk");
				main.set(new MainWindow(List.of(saved)) {
					@Override void exitApplication() { exits.incrementAndGet(); }
				});
				MainWindow window = main.get();
				try {
					var select = MainWindow.class.getDeclaredMethod("selectRepository", String.class);
					select.setAccessible(true);
					select.invoke(window, SAVED);
				} catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
				window.setSize(Math.min(760, window.getWidth()), Math.min(430, window.getHeight()));
			});
			// Flush the initial credential-free update check before configuring fixture access.
			SwingUtilities.invokeAndWait(() -> { });
			SwingUtilities.invokeAndWait(() -> {
				try {
					checkCompactMainWindow(main.get());
				} catch (Exception error) {
					throw new AssertionError(error);
				}
			});
			SwingUtilities.invokeAndWait(() -> main.get().setSize(1200, 700));
			SwingUtilities.invokeAndWait(() -> {
				try { checkHeader(main.get()); }
				catch (Exception error) { throw new AssertionError(error); }
			});
			SwingUtilities.invokeAndWait(() -> main.get().setSize(760, 430));
			SwingUtilities.invokeAndWait(() -> {
				try { checkCompactMainWindow(main.get()); }
				catch (Exception error) { throw new AssertionError(error); }
			});
			checkStructureDialog(main.get());
			Files.writeString(config, "github.user=fixture\ngithub.token=offline-fixture-only\n");
			Configurator.getInstance().reload();
			for (boolean cancelWithButton : new boolean[] { false, true }) {
				AtomicInteger interrupted = new AtomicInteger();
				CountDownLatch entered = new CountDownLatch(1);
				Class<?> reader = Class.forName(GitHubDataLoader.class.getName() + "$RepositoryReader");
				Object proxy = Proxy.newProxyInstance(reader.getClassLoader(), new Class<?>[] { reader }, (object, method, arguments) -> {
					if (!method.getName().equals("get"))
						throw new AssertionError("Unexpected fixture operation");
					if (SAVED.equals(arguments[0]))
						return completeRepository();
					entered.countDown();
					try { new CountDownLatch(1).await(); }
					catch (InterruptedException ex) {
						interrupted.incrementAndGet();
						Thread.currentThread().interrupt();
						throw new IOException("Interrupted fixture request", ex);
					}
					throw new AssertionError("Expected cancellation");
				});
				Field api = GitHubDataLoader.class.getDeclaredField("apiSource");
				api.setAccessible(true);
				api.set(loader, (Supplier<Object>) () -> proxy);
				RawDataStore originals = new RawDataStore(Configurator.getInstance().getRawDataDirectory());
				AtomicReference<byte[]> savedBytes = new AtomicReference<>();
				AtomicReference<String> answer = new AtomicReference<>();
				AtomicInteger stage = new AtomicInteger();
				SwingUtilities.invokeAndWait(() -> {
					Timer answers = new Timer(30, event -> {
						for (Window window : Window.getWindows()) {
							if (window instanceof JDialog dialog && dialog.isShowing() && "Download in progress".equals(dialog.getTitle())) {
								String choice = answer.getAndSet(null);
								if ("dismiss".equals(choice))
									dialog.dispatchEvent(new WindowEvent(dialog, WindowEvent.WINDOW_CLOSING));
								else if (choice != null)
									find(dialog, JOptionPane.class).setValue(choice);
							}
						}
					});
					Timer actions = new Timer(50, event -> {
						try {
							JDialog progress = (JDialog) field(main.get(), "activeDownloadDialog");
							if (progress == null || !progress.isShowing() || entered.getCount() != 0 || stage.get() >= 5)
								return;
							DownloadProgressPanel panel = find(progress, DownloadProgressPanel.class);
							if (stage.get() == 0) {
								progress.setSize(Math.min(420, progress.getWidth()), Math.min(230, progress.getHeight()));
								progress.validate();
								check(progress.getContentPane() == panel, "The progress dialog should not scroll as a whole");
								checkInside(panel.cancel, panel);
								checkInside(panel.activity, panel);
								check(panel.activity.getHeight() == 6, "Activity bar must remain thin after resizing");
								check(panel.activity.getForeground().equals(new java.awt.Color(0, 122, 255)),
										"Activity bar must use the standard blue accent");
								check(panel.activity.isIndeterminate(), "Activity must remain animated during download");
								checkInside(panel.phase, panel);
								checkInside(SwingUtilities.getAncestorOfClass(JScrollPane.class, panel.details), panel);
							}
							if (!panel.details.getText().contains("Complete — saved locally."))
								return;
							if (savedBytes.get() == null)
								savedBytes.set(Files.readAllBytes(originals.pathFor(SAVED)));
							int step = stage.getAndIncrement();
							if (step == 4 && cancelWithButton) {
								panel.cancel.doClick();
							} else {
								answer.set(step == 0 || step == 2 ? "dismiss" : step == 1 || step == 3 ? "Keep downloading" : "Cancel download");
								Window target = step == 2 || step == 3 ? main.get() : progress;
								target.dispatchEvent(new WindowEvent(target, WindowEvent.WINDOW_CLOSING));
							}
							if (step < 4) {
								check(interrupted.get() == 0, "Dismissing or keeping must not interrupt requests");
								check(panel.cancel.isEnabled() && progress.isShowing(), "Progress must remain active");
								check(!((CloseCoordinator) field(main.get(), "closing")).isRequested(), "Declining warnings must not schedule application exit");
							}
						} catch (Throwable ex) {
							failure.compareAndSet(null, ex);
							try { ((Runnable) field(main.get(), "cancelActiveDownload")).run(); }
							catch (Exception ignored) { }
						}
					});
					Timer timeout = new Timer(15000, event -> {
						failure.compareAndSet(null, new AssertionError("Desktop fixture timed out"));
						try { ((Runnable) field(main.get(), "cancelActiveDownload")).run(); }
						catch (Exception ignored) { }
					});
					timeout.setRepeats(false);
					answers.start(); actions.start(); timeout.start();
					try {
						var refresh = MainWindow.class.getDeclaredMethod("refreshRepositories", List.class);
						refresh.setAccessible(true);
						refresh.invoke(main.get(), new Object[] { null });
						check(failure.get() == null, "No desktop callback failures: " + failure.get());
						check(stage.get() == 5 && interrupted.get() > 0, "Only explicit cancellation interrupts requests");
						check(main.get().isShowing() && exits.get() == 0, "Cancelling progress must not exit the application");
						check(java.util.Arrays.equals(savedBytes.get(), Files.readAllBytes(originals.pathFor(SAVED))), "Completed original must be unchanged");
						check(originals.load(PENDING) == null, "Incomplete repository must not be promoted");
						@SuppressWarnings("unchecked")
						List<RepoStats> displayed = (List<RepoStats>) field(main.get(), "allRepos");
						check(displayed.stream().anyMatch(repo -> SAVED.equals(repo.getUrl()) && repo.isAnalysisComplete()), "Saved repository must be displayed after cancellation");
					} catch (Throwable ex) { failure.compareAndSet(null, ex); }
					finally { answers.stop(); actions.stop(); timeout.stop(); }
				});
				check(failure.get() == null, String.valueOf(failure.get()));
				System.out.println("PASS: main/progress warning X and Keep downloading preserve active requests; "
						+ (cancelWithButton ? "cancel button" : "confirmed progress close") + " keeps saved data and the application open");
			}
		} finally {
			SwingUtilities.invokeAndWait(() -> { for (Window window : Window.getWindows()) window.dispose(); });
		}
	}
}
