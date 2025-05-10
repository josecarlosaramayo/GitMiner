package aiss.gitminer.controller;

import aiss.gitminer.exception.IssueNotFoundException;
import aiss.gitminer.model.Issue;
import aiss.gitminer.model.Comment;
import aiss.gitminer.repository.IssueRepository;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/gitminer/issues")
@Tag(name = "Issues", description = "Endpoints para gestionar issues")
public class IssueController {

    @Autowired
    IssueRepository repository;

    @Operation(
            summary = "Obtener todos los issues",
            description = "Obtiene una lista paginada de todos los issues guardados",
            tags = { "issues", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Issues encontrados", content = { @Content(schema = @Schema(implementation = Issue.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "No se encontraron issues", content = { @Content(schema = @Schema()) })
    })
    @GetMapping
    public List<Issue> findAll(@Parameter(description = "Número de página")@RequestParam(defaultValue = "0") int page,
                               @Parameter(description = "Tamaño de la página")@RequestParam(defaultValue = "10") int  size,
                               @Parameter(description = "Título del issue")@RequestParam(required = false) String title,
                               @Parameter(description = "Estado del issue")@RequestParam(required = false) String state,
                               @Parameter(description = "ID del autor del issue")@RequestParam(required = false) String authorId,
                               @Parameter(description = "Orden de clasificación") @RequestParam(required = false) String order) throws IssueNotFoundException {
        Pageable paging;
        Sort sort = null;
        if (order != null) {
            if (order.startsWith("-")) {
                sort = Sort.by(Sort.Direction.DESC, order.substring(1));
            } else {
                sort = Sort.by(Sort.Direction.ASC, order);
            }
        }

        if (sort != null) {
            paging = PageRequest.of(page, size, sort);
        } else {
            paging = PageRequest.of(page, size);
        }

        Page<Issue> pageIssue;
        if( title != null) {
            pageIssue = repository.findByTitle(title, paging);
        } else if (state != null) {
            pageIssue = repository.findByState(state, paging);
        } else if (authorId != null) {
            pageIssue = repository.findByAuthor_Id(authorId, paging);
        }
        else {
            pageIssue = repository.findAll(paging);
        }

        if (pageIssue.getContent().isEmpty()) {
            throw new IssueNotFoundException();
        }
        return pageIssue.getContent();
    }

    @Operation(
            summary = "Obtener un issue por su ID",
            description = "Obtiene un issue especificando su ID",
            tags = { "issues", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Issue encontrado", content = { @Content(schema = @Schema(implementation = Issue.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description="Issue no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}")
    public Issue findOne(@Parameter(description = "ID del issue que se desea obtener") @PathVariable String id) throws IssueNotFoundException {
        Optional<Issue> issue = repository.findById(id);
        if (!issue.isPresent()) {
            throw new IssueNotFoundException();
        }
        return issue.get();
    }

    @Operation(
            summary = "Crear un nuevo issue",
            description = "Crea un nuevo issue.",
            tags = { "issues", "post" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Issue creado exitosamente", content = { @Content(schema = @Schema(implementation = Issue.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "400", description="Solicitud inválida", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Issue create(@Valid @RequestBody Issue issue) {
        return repository.save(issue);
    }

    @Operation(
            summary = "Actualizar un issue",
            description = "Actualiza un issue existente especificando su ID",
            tags = { "issues", "put" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Issue actualizado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Issue no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{id}")
    public void update(@Valid @RequestBody Issue updatedIssue, @Parameter(description = "ID del issue a actualizar") @PathVariable String id) throws IssueNotFoundException {
        if (!repository.existsById(id)) {
            throw new IssueNotFoundException();
        }
        Issue putIssue = new Issue(id, updatedIssue.getTitle(), updatedIssue.getDescription(), updatedIssue.getState(), updatedIssue.getCreatedAt(), updatedIssue.getUpdatedAt(), updatedIssue.getClosedAt(), updatedIssue.getLabels(), updatedIssue.getAuthor(), updatedIssue.getAssignee(), updatedIssue.getVotes(), updatedIssue.getComments(), updatedIssue.getProject());
        repository.save(putIssue);
    }

    @Operation(
            summary = "Eliminar un issue",
            description = "Elimina un issue existente especificando su ID",
            tags = { "issues", "delete" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Issue eliminado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Issue no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@Parameter(description = "ID del issue a eliminar") @PathVariable String id) throws IssueNotFoundException {
        if (!repository.existsById(id)) {
            throw new IssueNotFoundException();
        }
        repository.deleteById(id);
    }

    @Operation(
            summary = "Obtener comentarios de un issue",
            description = "Obtiene una lista de comentarios para un issue específico por su ID",
            tags = { "issues", "comments", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comentarios encontrados", content = { @Content(schema = @Schema(implementation = Comment.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "Issue no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}/comments")
    public List<Comment> findCommentsByIssueId(@Parameter(description = "ID del issue del que se desean obtener los comentarios") @PathVariable String id) throws IssueNotFoundException {
        Optional<Issue> issue = repository.findById(id);
        if (!issue.isPresent()) {
            throw new IssueNotFoundException();
        }
        return issue.get().getComments();
    }
}
