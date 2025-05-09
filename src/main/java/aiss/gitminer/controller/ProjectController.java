package aiss.gitminer.controller;

import aiss.gitminer.exception.ProjectNotFoundException;
import aiss.gitminer.model.Project;
import aiss.gitminer.repository.ProjectRepository;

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
@RequestMapping("/gitminer/projects")
@Tag(name = "Projects", description = "Endpoints para gestionar proyectos")
public class ProjectController {

    @Autowired
    ProjectRepository repository;

    @Operation(
            summary = "Obtener todos los proyectos",
            description = "Obtiene una lista paginada de todos los proyectos guardados",
            tags = { "projects", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Proyectos encontrados", content = { @Content(schema = @Schema(implementation = Project.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "No se encontraron proyectos", content = { @Content(schema = @Schema()) })
    })
    @GetMapping
    public List<Project> findAll(@Parameter(description = "Número de página")@RequestParam(defaultValue = "0") int page,
                                 @Parameter(description = "Tamaño de la página")@RequestParam(defaultValue = "10") int  size,
                                 @Parameter(description = "Nombre del proyecto")@RequestParam(required = false) String name,
                                 @Parameter(description = "Orden de clasificación") @RequestParam(required = false) String order) throws ProjectNotFoundException {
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


        Page<Project> pageProject;
        if( name != null) {
            pageProject = repository.findByName(name, paging);
        } else {
            pageProject = repository.findAll(paging);
        }

        if (pageProject.getContent().isEmpty()) {
            throw new ProjectNotFoundException();
        }
        return pageProject.getContent();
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
    public Project findOne(@Parameter(description = "ID de GitHub del proyecto que se desea obtener") @PathVariable String id) throws ProjectNotFoundException {
        Optional<Project> project = repository.findById(id);
        if (!project.isPresent()) {
            throw new ProjectNotFoundException();
        }
        return project.get();
    }

    @Operation(
            summary = "Crear un nuevo proyecto",
            description = "Crea un nuevo proyecto. Nota: Este endpoint no debe usarse para ingesta completa, use /gitminer/repositories POST.",
            tags = { "projects", "post" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Proyecto creado exitosamente", content = { @Content(schema = @Schema(implementation = Project.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "400", description="Solicitud inválida", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Project create(@Valid @RequestBody Project project) {
        return repository.save(project);
    }

    @Operation(
            summary = "Actualizar un proyecto",
            description = "Actualiza un proyecto existente especificando su ID de GitHub",
            tags = { "projects", "put" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Proyecto actualizado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Proyecto no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{id}")
    public void update(@Valid @RequestBody Project updatedProject, @Parameter(description = "ID de GitHub del proyecto a actualizar") @PathVariable String id) throws ProjectNotFoundException {
        if (!repository.existsById(id)) {
            throw new ProjectNotFoundException();
        }
        Project putProject = new Project(id, updatedProject.getName(), updatedProject.getWebUrl(), updatedProject.getCommits(), updatedProject.getIssues());
        repository.save(putProject);
    }

    @Operation(
            summary = "Eliminar un proyecto",
            description = "Elimina un proyecto existente especificando su ID de GitHub",
            tags = { "projects", "delete" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Proyecto eliminado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Proyecto no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@Parameter(description = "ID de GitHub del proyecto a eliminar") @PathVariable String id) throws ProjectNotFoundException {
        if (!repository.existsById(id)) {
            throw new ProjectNotFoundException();
        }
        repository.deleteById(id);
    }
}
