package aiss.gitminer.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "GMUser")
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    @Id
    @JsonProperty("id")
    private String id;

    @JsonProperty("username")
    @NotEmpty(message = "The username cannot be empty")
    private String username;

    @JsonProperty("name")
    private String name;

    @JsonProperty("avatar_url")
    private String avatarUrl;

    @JsonProperty("web_url")
    private String webUrl;


    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY, mappedBy = "author")

    @JsonIgnore
    private List<Comment> authoredComments = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY, mappedBy = "author")

    @JsonIgnore
    private List<Issue> authoredIssues = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY, mappedBy = "assignee")

    @JsonIgnore
    private List<Issue> assignedIssues = new ArrayList<>();

    public User() {
        this.authoredComments = new ArrayList<>();
        this.authoredIssues = new ArrayList<>();
        this.assignedIssues = new ArrayList<>();
    }

    public User(String id, String username, String name, String avatarUrl, String webUrl) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.avatarUrl = avatarUrl;
        this.webUrl = webUrl;
        this.authoredComments = new ArrayList<>();
        this.authoredIssues = new ArrayList<>();
        this.assignedIssues = new ArrayList<>();
    }

    public User(String id, String username, String name, String avatarUrl, String webUrl, List<Comment> authoredComments, List<Issue> authoredIssues, List<Issue> assignedIssues) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.avatarUrl = avatarUrl;
        this.webUrl = webUrl;
        this.authoredComments = authoredComments != null ? new ArrayList<>(authoredComments) : new ArrayList<>();
        this.authoredIssues = authoredIssues != null ? new ArrayList<>(authoredIssues) : new ArrayList<>();
        this.assignedIssues = assignedIssues != null ? new ArrayList<>(assignedIssues) : new ArrayList<>();

        if (this.authoredComments != null) {
            for (Comment comment : this.authoredComments) {
                comment.setAuthor(this);
            }
        }
        if (this.authoredIssues != null) {
            for (Issue issue : this.authoredIssues) {
                issue.setAuthor(this);
            }
        }
        if (this.assignedIssues != null) {
            for (Issue issue : this.assignedIssues) {
                issue.setAssignee(this);
            }
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getWebUrl() { return webUrl; }
    public void setWebUrl(String webUrl) { this.webUrl = webUrl; }

    public List<Comment> getAuthoredComments() { return authoredComments; }
    public List<Issue> getAuthoredIssues() { return authoredIssues; }
    public List<Issue> getAssignedIssues() { return assignedIssues; }

    public void setAuthoredComments(List<Comment> authoredComments) {
        this.authoredComments = authoredComments != null ? authoredComments : new ArrayList<>();
        if (this.authoredComments != null) {
            for (Comment comment : this.authoredComments) {
                comment.setAuthor(this);
            }
        }
    }
    public void setAuthoredIssues(List<Issue> authoredIssues) {
        this.authoredIssues = authoredIssues != null ? authoredIssues : new ArrayList<>();
        if (this.authoredIssues != null) {
            for (Issue issue : this.authoredIssues) {
                issue.setAuthor(this);
            }
        }
    }
    public void setAssignedIssues(List<Issue> assignedIssues) {
        this.assignedIssues = assignedIssues != null ? assignedIssues : new ArrayList<>();
        if (this.assignedIssues != null) {
            for (Issue issue : this.assignedIssues) {
                issue.setAssignee(this);
            }
        }
    }

    public void addAuthoredComment(Comment comment) {
        if (this.authoredComments == null) this.authoredComments = new ArrayList<>();
        if (!this.authoredComments.contains(comment)) {
            this.authoredComments.add(comment);
            comment.setAuthor(this);
        }
    }

    public void removeAuthoredComment(Comment comment) {
        if (this.authoredComments != null) {
            this.authoredComments.remove(comment);
            comment.setAuthor(null);
        }
    }

    public void addAuthoredIssue(Issue issue) {
        if (this.authoredIssues == null) this.authoredIssues = new ArrayList<>();
        if (!this.authoredIssues.contains(issue)) {
            this.authoredIssues.add(issue);
            issue.setAuthor(this);
        }
    }

    public void removeAuthoredIssue(Issue issue) {
        if (this.authoredIssues != null) {
            this.authoredIssues.remove(issue);
            issue.setAuthor(null);
        }
    }

    public void addAssignedIssue(Issue issue) {
        if (this.assignedIssues == null) this.assignedIssues = new ArrayList<>();
        if (!this.assignedIssues.contains(issue)) {
            this.assignedIssues.add(issue);
            issue.setAssignee(this);
        }
    }

    public void removeAssignedIssue(Issue issue) {
        if (this.assignedIssues != null) {
            this.assignedIssues.remove(issue);
            issue.setAssignee(null);
        }
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", name='" + name + '\'' +
                ", avatarUrl='" + avatarUrl + '\'' +
                ", webUrl='" + webUrl + '\'' +
                ", authoredCommentsSize=" + (authoredComments != null ? authoredComments.size() : 0) +
                ", authoredIssuesSize=" + (authoredIssues != null ? authoredIssues.size() : 0) +
                ", assignedIssuesSize=" + (assignedIssues != null ? assignedIssues.size() : 0) +
                '}';
    }
}
