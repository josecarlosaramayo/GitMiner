package aiss.gitminer.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

import aiss.gitminer.model.Project;
import aiss.gitminer.model.Commit;
import aiss.gitminer.model.Issue;
import aiss.gitminer.model.Comment;
import aiss.gitminer.model.User;


@JsonIgnoreProperties(ignoreUnknown = true)
public class GitMinerPayload {

    @JsonProperty("project")
    @NotNull(message = "Project cannot be null")
    @Valid
    private Project project;

    @JsonProperty("commits")
    @Valid
    private List<Commit> commits;

    @JsonProperty("issues")
    @Valid
    private List<Issue> issues;

    @JsonProperty("comments")
    @Valid
    private List<Comment> comments;

    @JsonProperty("users")
    @Valid
    private List<User> users;

    public GitMinerPayload() {
    }

    public GitMinerPayload(Project project, List<Commit> commits, List<Issue> issues, List<Comment> comments, List<User> users) {
        this.project = project;
        this.commits = commits;
        this.issues = issues;
        this.comments = comments;
        this.users = users;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public List<Commit> getCommits() {
        return commits;
    }

    public void setCommits(List<Commit> commits) {
        this.commits = commits;
    }

    public List<Issue> getIssues() {
        return issues;
    }

    public void setIssues(List<Issue> issues) {
        this.issues = issues;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }
}
