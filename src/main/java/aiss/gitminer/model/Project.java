package aiss.gitminer.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Project")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Project {

    @Id
    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    @NotEmpty(message = "The name of the project cannot be empty")
    private String name;

    @JsonProperty("web_url")
    @NotEmpty(message = "The URL of the project cannot be empty")
    private String webUrl;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @JsonManagedReference("project-commit")
    private List<Commit> commits = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @JsonManagedReference("project-issue")
    private List<Issue> issues = new ArrayList<>();

    public Project() {
        this.commits = new ArrayList<>();
        this.issues = new ArrayList<>();
    }

    public Project(String id, String name, String webUrl) {
        this.id = id;
        this.name = name;
        this.webUrl = webUrl;
        this.commits = new ArrayList<>();
        this.issues = new ArrayList<>();
    }

    public Project(String id, String name, String webUrl, List<Commit> commits, List<Issue> issues) {
        this.id = id;
        this.name = name;
        this.webUrl = webUrl;
        this.commits = commits != null ? new ArrayList<>(commits) : new ArrayList<>();
        this.issues = issues != null ? new ArrayList<>(issues) : new ArrayList<>();
        if (this.commits != null) {
            for (Commit commit : this.commits) {
                commit.setProject(this);
            }
        }
        if (this.issues != null) {
            for (Issue issue : this.issues) {
                issue.setProject(this);
            }
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getWebUrl() { return webUrl; }
    public void setWebUrl(String webUrl) { this.webUrl = webUrl; }
    public List<Commit> getCommits() { return commits; }
    public void setCommits(List<Commit> commits) {
        this.commits = commits != null ? commits : new ArrayList<>();
        if (this.commits != null) {
            for (Commit commit : this.commits) {
                commit.setProject(this);
            }
        }
    }
    public List<Issue> getIssues() { return issues; }
    public void setIssues(List<Issue> issues) {
        this.issues = issues != null ? issues : new ArrayList<>();
        if (this.issues != null) {
            for (Issue issue : this.issues) {
                issue.setProject(this);
            }
        }
    }

    @Override
    public String toString() {
        return "Project{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", webUrl='" + webUrl + '\'' +
                ", commitsSize=" + (commits != null ? commits.size() : 0) +
                ", issuesSize=" + (issues != null ? issues.size() : 0) +
                '}';
    }
}
