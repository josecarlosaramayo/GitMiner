package aiss.gitminer.controller;

import aiss.gitminer.exception.CommentNotFoundException;
import aiss.gitminer.model.Comment;
import aiss.gitminer.repository.CommentRepository;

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
@RequestMapping("/gitminer/comments")
@Tag(name = "Comments", description = "Endpoints para gestionar comentarios")
public class CommentController {

    @Autowired
    CommentRepository repository;

    @Operation(
            summary = "Obtener todos los comentarios",
            description = "Obtiene una lista paginada de todos los comentarios guardados",
            tags = { "comments", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comentarios encontrados", content = { @Content(schema = @Schema(implementation = Comment.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "No se encontraron comentarios", content = { @Content(schema = @Schema()) })
    })
    @GetMapping
    public List<Comment> findAll(@Parameter(description = "Número de página")@RequestParam(defaultValue = "0") int page,
                                 @Parameter(description = "Tamaño de la página")@RequestParam(defaultValue = "10") int  size,
                                 @Parameter(description = "Cuerpo del comentario")@RequestParam(required = false) String body,
                                 @Parameter(description = "Orden de clasificación") @RequestParam(required = false) String order) throws CommentNotFoundException {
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

        Page<Comment> pageComment;
        if( body != null) {
            pageComment = repository.findByBodyContaining(body, paging);
        } else {
            pageComment = repository.findAll(paging);
        }

        if (pageComment.getContent().isEmpty()) {
            throw new CommentNotFoundException();
        }
        return pageComment.getContent();
    }

    @Operation(
            summary = "Obtener un comentario por su ID",
            description = "Obtiene un comentario especificando su ID",
            tags = { "comments", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comentario encontrado", content = { @Content(schema = @Schema(implementation = Comment.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description="Comentario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}")
    public Comment findOne(@Parameter(description = "ID del comentario que se desea obtener") @PathVariable String id) throws CommentNotFoundException {
        Optional<Comment> comment = repository.findById(id);
        if (!comment.isPresent()) {
            throw new CommentNotFoundException();
        }
        return comment.get();
    }

    @Operation(
            summary = "Crear un nuevo comentario",
            description = "Crea un nuevo comentario.",
            tags = { "comments", "post" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Comentario creado exitosamente", content = { @Content(schema = @Schema(implementation = Comment.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "400", description="Solicitud inválida", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Comment create(@Valid @RequestBody Comment comment) {
        return repository.save(comment);
    }

    @Operation(
            summary = "Actualizar un comentario",
            description = "Actualiza un comentario existente especificando su ID",
            tags = { "comments", "put" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Comentario actualizado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Comentario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{id}")
    public void update(@Valid @RequestBody Comment updatedComment, @Parameter(description = "ID del comentario a actualizar") @PathVariable String id) throws CommentNotFoundException {
        if (!repository.existsById(id)) {
            throw new CommentNotFoundException();
        }
        Comment putComment = new Comment(id, updatedComment.getBody(), updatedComment.getCreatedAt(), updatedComment.getUpdatedAt(), updatedComment.getAuthor(), updatedComment.getIssue());
        repository.save(putComment);
    }

    @Operation(
            summary = "Eliminar un comentario",
            description = "Elimina un comentario existente especificando su ID",
            tags = { "comments", "delete" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Comentario eliminado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Comentario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@Parameter(description = "ID del comentario a eliminar") @PathVariable String id) throws CommentNotFoundException {
        if (!repository.existsById(id)) {
            throw new CommentNotFoundException();
        }
        repository.deleteById(id);
    }
}
