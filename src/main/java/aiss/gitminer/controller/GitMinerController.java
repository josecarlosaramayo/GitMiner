package aiss.gitminer.controller;

import aiss.gitminer.exception.ProjectNotFoundException;
import aiss.gitminer.model.GitMinerPayload;
import aiss.gitminer.model.Project;
import aiss.gitminer.model.User;
import aiss.gitminer.repository.ProjectRepository;
import aiss.gitminer.repository.UserRepository;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/gitminer/repositories")
@Tag(name = "GitMiner Ingestion", description = "Endpoint para recibir y guardar datos minados de Git")
public class GitMinerController {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Operation(
            summary = "Recibir y guardar datos de un repositorio minado",
            description = "Recibe un payload con datos de un repositorio (proyecto, commits, issues, comentarios, usuarios) y los guarda en la base de datos.",
            tags = { "gitminer-ingestion", "post" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Datos guardados correctamente", content = { @Content(schema = @Schema(implementation = Project.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "400", description="Payload inválido", content = { @Content(schema = @Schema()) })
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Project ingestRepositoryData(@Valid @RequestBody GitMinerPayload payload) {

        Set<User> allUsersInPayload = new HashSet<>();
        if (payload.getUsers() != null) {
            allUsersInPayload.addAll(payload.getUsers());
        }
        if (payload.getIssues() != null) {
            for (aiss.gitminer.model.Issue issue : payload.getIssues()) {
                if (issue.getAuthor() != null && issue.getAuthor().getId() != null) {
                    allUsersInPayload.add(issue.getAuthor());
                }
                if (issue.getAssignee() != null && issue.getAssignee().getId() != null) {
                    allUsersInPayload.add(issue.getAssignee());
                }
                if (issue.getComments() != null) {
                    for (aiss.gitminer.model.Comment comment : issue.getComments()) {
                        if (comment.getAuthor() != null && comment.getAuthor().getId() != null) {
                            allUsersInPayload.add(comment.getAuthor());
                        }
                    }
                }
            }
        }

        Map<String, User> uniqueUsers = new HashMap<>();

        for (User user : allUsersInPayload) {
            if (user.getId() != null && !user.getId().isEmpty()) {
                Optional<User> existingUser = userRepository.findById(user.getId());
                if (existingUser.isPresent()) {
                    uniqueUsers.put(user.getId(), existingUser.get());
                } else {
                    User savedUser = userRepository.save(user);
                    uniqueUsers.put(savedUser.getId(), savedUser);
                }
            }
        }

        if (payload.getIssues() != null) {
            for (aiss.gitminer.model.Issue issue : payload.getIssues()) {
                if (issue.getAuthor() != null && issue.getAuthor().getId() != null && !issue.getAuthor().getId().isEmpty()) {
                    User uniqueAuthor = uniqueUsers.get(issue.getAuthor().getId());
                    if (uniqueAuthor != null) {
                        issue.setAuthor(uniqueAuthor);
                    }
                }
                if (issue.getAssignee() != null && issue.getAssignee().getId() != null && !issue.getAssignee().getId().isEmpty()) {
                    User uniqueAssignee = uniqueUsers.get(issue.getAssignee().getId());
                    if (uniqueAssignee != null) {
                        issue.setAssignee(uniqueAssignee);
                    }
                }

                if (issue.getComments() != null) {
                    for (aiss.gitminer.model.Comment comment : issue.getComments()) {
                        if (comment.getAuthor() != null && comment.getAuthor().getId() != null && !comment.getAuthor().getId().isEmpty()) {
                            User uniqueAuthor = uniqueUsers.get(comment.getAuthor().getId());
                            if (uniqueAuthor != null) {
                                comment.setAuthor(uniqueAuthor);
                            }
                        }
                    }
                }
            }
        }

        Project project = payload.getProject();
        if (project != null) {
            project.setCommits(payload.getCommits());
            project.setIssues(payload.getIssues());

            if (project.getCommits() != null) {
                for (aiss.gitminer.model.Commit commit : project.getCommits()) {
                    commit.setProject(project);
                }
            }
            if (project.getIssues() != null) {
                for (aiss.gitminer.model.Issue issue : project.getIssues()) {
                    issue.setProject(project);
                }
            }

            if (project.getIssues() != null) {
                for (aiss.gitminer.model.Issue issue : project.getIssues()) {
                    if (issue.getComments() != null) {
                        for (aiss.gitminer.model.Comment comment : issue.getComments()) {
                            comment.setIssue(issue);
                        }
                    }
                }
            }
        }

        Project savedProject = projectRepository.save(project);

        return savedProject;
    }

    @Operation(
            summary = "Obtener un proyecto por su ID",
            description = "Obtiene un proyecto especificando su ID de GitHub",
            tags = { "projects", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Proyecto encontrado", content = { @Content(schema = @Schema(implementation = Project.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description="Proyecto no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}")
    public Project findProjectById(@Parameter(description = "ID de GitHub del proyecto que se desea obtener") @PathVariable String id) throws ProjectNotFoundException {
        Optional<Project> project = projectRepository.findById(id);
        if (!project.isPresent()) {
            throw new ProjectNotFoundException();
        }
        return project.get();
    }
}
