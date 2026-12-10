// IAG (herramientas: ChatGPT (OpenAI), Claude Code (Anthropic))
// SIN CAMBIOS

/*
 * AI ASSISTANCE AND REVIEW DISCLOSURE
 *
 * The initial version of this codebase was developed in 2024 with partial
 * assistance from ChatGPT (OpenAI).
 *
 * From July to September 2026, the codebase was reviewed and audited using
 * Claude Code (Anthropic).
 *
 * The resulting version was reviewed, tested, and refined to identify and
 * correct issues within the scope of the performed verification activities.
 */

package es.deusto.prog3.githubanalyzer.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class RepoStats implements Serializable, Comparable<RepoStats>, Cloneable {

	private static final long serialVersionUID = 1L;

	private String url;
	private String name;
	private String group;
	private Integer teamSize;
	private int authorCount;
	private boolean analysisComplete;
	private long dataCapturedAt;

	public long getDataCapturedAt() {
		return dataCapturedAt;
	}

	public void setDataCapturedAt(long capturedAt) {
		dataCapturedAt = capturedAt;
	}

	public Integer getTeamSize() {
		return teamSize;
	}

	public void setTeamSize(Integer size) {
		if (size != null && size <= 0)
			throw new IllegalArgumentException("Team size must be positive.");
		teamSize = size;
	}

	/**
	 * A metadata projection; downloaded metrics and contributor records are reused,
	 * not mutated.
	 */
	public RepoStats withSettings(RepositoryConfig settings) {
		if (!Objects.equals(url, settings.url()))
			throw new IllegalArgumentException("Settings belong to another repository.");
		try {
			RepoStats copy = (RepoStats) super.clone();
			copy.setGroup(settings.group());
			copy.setTeamSize(settings.teamSize());
			return copy;
		} catch (CloneNotSupportedException ex) {
			throw new AssertionError(ex);
		}
	}

	public int getAuthorCount() {
		return authorCount;
	}

	public void setAuthorCount(int count) {
		authorCount = count;
	}

	public boolean isAnalysisComplete() {
		return analysisComplete;
	}

	public void setAnalysisComplete(boolean complete) {
		analysisComplete = complete;
	}

	private List<UserStats> userStats = new ArrayList<>();
	private long creationDate;
	private long firstCommit = -1;
	private long lastCommit = -1;
	private int branches;
	private String defaultBranch;

	private int commits;
	private int mergeCommits;
	private int codeLines;
	private int linesAdded, linesDeleted, linesChanged;
	private int externalReferences;
	private boolean isPublic;
	private long lastPushTime;
	// Bumped when cached metric calculations change. The original field name is
	// retained for serialization compatibility; old caches use 0 and refresh once.
	private int fileSnapshotVersion;

	private Map<String, Integer> fileTypeMap = new TreeMap<>();

	public int getBranches() {
		return branches;
	}

	public void setBranches(int branches) {
		this.branches = branches;
	}


	public String getDefaultBranch() {
		return defaultBranch == null ? "" : defaultBranch;
	}

	public void setDefaultBranch(String defaultBranch) {
		this.defaultBranch = defaultBranch;
	}
	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<UserStats> getUserStats() {
		return userStats;
	}

	public void setUserStats(List<UserStats> userStats) {
		this.userStats = userStats;
	}

	public void addUserStats(UserStats user) {
		if (user != null && !userStats.contains(user)) {
			userStats.add(user);
		}
	}

	public long getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(long creationDate) {
		this.creationDate = creationDate;
	}

	public long getFirstCommit() {
		return firstCommit;
	}

	public void setFirstCommit(long firstCommit) {
		this.firstCommit = firstCommit;
	}

	public long getLastCommit() {
		return lastCommit;
	}

	public void setLastCommit(long lastCommit) {
		this.lastCommit = lastCommit;
	}

	public int getCommits() {
		return commits;
	}

	public void setCommits(int commits) {
		this.commits = commits;
	}

	/**
	 * Number of unique merge commits (parents &gt; 1) among the analyzed commits.
	 */
	public int getMergeCommits() {
		return mergeCommits;
	}

	public void setMergeCommits(int mergeCommits) {
		this.mergeCommits = mergeCommits;
	}

	/**
	 * Non-merge commits = total unique commits minus merge commits (never
	 * negative).
	 */
	public int getNonMergeCommits() {
		return Math.max(0, commits - mergeCommits);
	}

	public int getCodeLines() {
		return codeLines;
	}

	public void setCodeLines(int codeLines) {
		this.codeLines = codeLines;
	}

	public int getExternalReferences() {
		return externalReferences;
	}

	public void setExternalReferences(int externalReferences) {
		this.externalReferences = externalReferences;
	}

	public int getLinesAdded() {
		return linesAdded;
	}

	public void setLinesAdded(int linesAdded) {
		this.linesAdded = linesAdded;
	}

	public Map<String, Integer> getFileTypeMap() {
		return fileTypeMap;
	}

	public void setFileTypeMap(Map<String, Integer> fileTypeMap) {
		this.fileTypeMap = fileTypeMap;
	}

	public boolean isPublic() {
		return isPublic;
	}

	public void setPublic(boolean isPublic) {
		this.isPublic = isPublic;
	}

	public String getGroup() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	@Override
	public int hashCode() {
		return Objects.hash(url);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		RepoStats other = (RepoStats) obj;
		return Objects.equals(url, other.url);
	}

	/**
	 * Presentation order by group, name and URL. This order is inconsistent with
	 * URL-only equality when repository metadata differs; use URL keys for identity
	 * and deduplication, and lists for presentation sorting.
	 */
	@Override
	public int compareTo(RepoStats o) {
		if (o == null)
			return 1;
		String thisGroup = this.group == null ? "" : this.group;
		String oGroup = o.group == null ? "" : o.group;
		int cmp = thisGroup.compareTo(oGroup);
		if (cmp != 0)
			return cmp;
		String thisName = this.name == null ? "" : this.name;
		String oName = o.name == null ? "" : o.name;
		cmp = thisName.compareTo(oName);
		if (cmp != 0)
			return cmp;
		String thisUrl = this.url == null ? "" : this.url;
		String oUrl = o.url == null ? "" : o.url;
		return thisUrl.compareTo(oUrl);
	}

	public long getLastPushTime() {
		return lastPushTime;
	}

	public void setLastPushTime(long lastPushTime) {
		this.lastPushTime = lastPushTime;
	}

	public int getFileSnapshotVersion() {
		return fileSnapshotVersion;
	}

	public void setFileSnapshotVersion(int fileSnapshotVersion) {
		this.fileSnapshotVersion = fileSnapshotVersion;
	}

	public int getLinesDeleted() {
		return linesDeleted;
	}

	public void setLinesDeleted(int linesDeleted) {
		this.linesDeleted = linesDeleted;
	}

	public int getLinesChanged() {
		return linesChanged;
	}

	public void setLinesChanged(int linesChanged) {
		this.linesChanged = linesChanged;
	}
}
