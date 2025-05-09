package aiss.gitminer.controller;

import aiss.gitminer.exception.CommitNotFoundException;
import aiss.gitminer.model.Commit;
import aiss.gitminer.repository.CommitRepository;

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
@RequestMapping("/gitminer/commits")
@Tag(name = "Commits", description = "Endpoints para gestionar commits")
public class CommitController {

    @Autowired
    CommitRepository repository;

    @Operation(
            summary = "Obtener todos los commits",
            description = "Obtiene una lista paginada de todos los commits guardados",
            tags = { "commits", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Commits encontrados", content = { @Content(schema = @Schema(implementation = Commit.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "No se encontraron commits", content = { @Content(schema = @Schema()) })
    })
    @GetMapping
    public List<Commit> findAll(@Parameter(description = "Número de página")@RequestParam(defaultValue = "0") int page,
                                @Parameter(description = "Tamaño de la página")@RequestParam(defaultValue = "10") int  size,
                                @Parameter(description = "Nombre del autor del commit")@RequestParam(required = false) String authorName,
                                @Parameter(description = "Orden de clasificación") @RequestParam(required = false) String order) throws CommitNotFoundException {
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

        Page<Commit> pageCommit;
        if( authorName != null) {
            pageCommit = repository.findByAuthorName(authorName, paging);
        } else {
            pageCommit = repository.findAll(paging);
        }

        if (pageCommit.getContent().isEmpty()) {
            throw new CommitNotFoundException();
        }
        return pageCommit.getContent();
    }

    @Operation(
            summary = "Obtener un commit por su ID",
            description = "Obtiene un commit especificando su SHA",
            tags = { "commits", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Commit encontrado", content = { @Content(schema = @Schema(implementation = Commit.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description="Commit no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}")
    public Commit findOne(@Parameter(description = "SHA del commit que se desea obtener") @PathVariable String id) throws CommitNotFoundException {
        Optional<Commit> commit = repository.findById(id);
        if (!commit.isPresent()) {
            throw new CommitNotFoundException();
        }
        return commit.get();
    }

    @Operation(
            summary = "Crear un nuevo commit",
            description = "Crea un nuevo commit.",
            tags = { "commits", "post" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Commit creado exitosamente", content = { @Content(schema = @Schema(implementation = Commit.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "400", description="Solicitud inválida", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Commit create(@Valid @RequestBody Commit commit) {
        return repository.save(commit);
    }

    @Operation(
            summary = "Actualizar un commit",
            description = "Actualiza un commit existente especificando su SHA",
            tags = { "commits", "put" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Commit actualizado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Commit no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{id}")
    public void update(@Valid @RequestBody Commit updatedCommit, @Parameter(description = "SHA del commit a actualizar") @PathVariable String id) throws CommitNotFoundException {
        if (!repository.existsById(id)) {
            throw new CommitNotFoundException();
        }
        Commit putCommit = new Commit(id, updatedCommit.getTitle(), updatedCommit.getMessage(), updatedCommit.getAuthorName(), updatedCommit.getAuthorEmail(), updatedCommit.getAuthoredDate(), updatedCommit.getWebUrl(), updatedCommit.getProject());
        repository.save(putCommit);
    }

    @Operation(
            summary = "Eliminar un commit",
            description = "Elimina un commit existente especificando su SHA",
            tags = { "commits", "delete" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Commit eliminado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Commit no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@Parameter(description = "SHA del commit a eliminar") @PathVariable String id) throws CommitNotFoundException {
        if (!repository.existsById(id)) {
            throw new CommitNotFoundException();
        }
        repository.deleteById(id);
    }
}
