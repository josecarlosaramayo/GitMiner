package aiss.gitminer.model;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Issue")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Issue {

    @Id
    @JsonProperty("id")
    private String id;

    @JsonProperty("title")
    @NotEmpty(message = "The title cannot be empty.")
    private String title;

    @JsonProperty("description")
    @Column(columnDefinition="TEXT")
    private String description;

    @JsonProperty("state")
    @NotEmpty(message = "The state cannot be empty.")
    private String state;

    @JsonProperty("created_at")
    @NotEmpty(message = "The field created_at cannot be empty.")
    private String createdAt;

    @JsonProperty("updated_at")
    private String updatedAt;

    @JsonProperty("closed_at")
    private String closedAt;

    @JsonProperty("labels")
    @ElementCollection
    private List<String> labels = new ArrayList<>();

    @ManyToOne
    @NotNull(message = "The author of the issue cannot be null")
    @JoinColumn(name = "author_id", referencedColumnName = "id", nullable = false)
    @JsonProperty("author")
    @JsonBackReference("user-issue-author")
    private User author;

    @ManyToOne
    @JoinColumn(name = "assignee_id", referencedColumnName = "id")
    @JsonProperty("assignee")
    @JsonBackReference("user-issue-assignee")
    private User assignee;

    @JsonProperty("votes")
    private Integer votes;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY, mappedBy = "issue")
    @JsonManagedReference("issue-comment")
    @JsonProperty("comments")
    private List<Comment> comments = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "project_id", referencedColumnName = "id", nullable = false)
    @NotNull(message = "The project cannot be null.")
    @JsonBackReference("project-issue")
    private Project project;

    public Issue() {
        this.labels = new ArrayList<>();
        this.comments = new ArrayList<>();
    }

    public Issue(String id, String title, String description, String state, String createdAt, String updatedAt, String closedAt, List<String> labels, User author, User assignee, Integer votes, List<Comment> comments, Project project) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.state = state;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.closedAt = closedAt;
        this.author = author;
        this.assignee = assignee;
        this.votes = votes;
        this.project = project;

        if (labels != null) {
            this.labels = new ArrayList<>(labels);
        } else {
            this.labels = new ArrayList<>();
        }

        if (comments != null) {
            this.comments = new ArrayList<>(comments);
            for (Comment comment : this.comments) {
                comment.setIssue(this);
            }
        } else {
            this.comments = new ArrayList<>();
        }
    }

    public Issue(String id, String title, String description, String state, String createdAt, String updatedAt, String closedAt, List<String> labels, Integer votes) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.state = state;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.closedAt = closedAt;
        this.votes = votes;

        if (labels != null) {
            this.labels = new ArrayList<>(labels);
        } else {
            this.labels = new ArrayList<>();
        }
        this.comments = new ArrayList<>();
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    public String getClosedAt() { return closedAt; }
    public void setClosedAt(String closedAt) { this.closedAt = closedAt; }
    public List<String> getLabels() { return labels; }
    public void setLabels(List<String> labels) { this.labels = labels; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) {
        this.author = author;
    }

    public User getAssignee() { return assignee; }
    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }

    public Integer getVotes() { return votes; }
    public void setVotes(Integer votes) { this.votes = votes; }

    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) {
        this.comments = comments != null ? comments : new ArrayList<>();
        if (this.comments != null) {
            for (Comment comment : this.comments) {
                comment.setIssue(this);
            }
        }
    }

    public Project getProject() { return project; }
    public void setProject(Project project) {
        this.project = project;
    }


    @Override
    public String toString() {
        return "Issue{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", state='" + state + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                ", closedAt='" + closedAt + '\'' +
                ", labels=" + (labels != null ? labels.size() + " labels" : "null") +
                ", votes=" + votes +
                ", authorId=" + (author != null ? author.getId() : "null") +
                ", assigneeId=" + (assignee != null ? assignee.getId() : "null") +
                ", commentsSize=" + (comments != null ? comments.size() : 0) +
                '}';
    }
}
