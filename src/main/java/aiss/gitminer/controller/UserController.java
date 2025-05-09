package aiss.gitminer.controller;

import aiss.gitminer.exception.UserNotFoundException;
import aiss.gitminer.model.User;
import aiss.gitminer.model.Comment;
import aiss.gitminer.model.Issue;
import aiss.gitminer.repository.UserRepository;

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
@RequestMapping("/gitminer/users")
@Tag(name = "Users", description = "Endpoints para gestionar usuarios")
public class UserController {

    @Autowired
    UserRepository repository;

    @Operation(
            summary = "Obtener todos los usuarios",
            description = "Obtiene una lista paginada de todos los usuarios guardados",
            tags = { "users", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuarios encontrados", content = { @Content(schema = @Schema(implementation = User.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "No se encontraron usuarios", content = { @Content(schema = @Schema()) })
    })
    @GetMapping
    public List<User> findAll(@Parameter(description = "Número de página")@RequestParam(defaultValue = "0") int page,
                              @Parameter(description = "Tamaño de la página")@RequestParam(defaultValue = "10") int  size,
                              @Parameter(description = "Nombre de usuario")@RequestParam(required = false) String username,
                              @Parameter(description = "Nombre real del usuario")@RequestParam(required = false) String name,
                              @Parameter(description = "Orden de clasificación") @RequestParam(required = false) String order) throws UserNotFoundException {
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

        Page<User> pageUser;
        if( username != null) {
            pageUser = repository.findByUsername(username, paging);
        } else if (name != null) {
            pageUser = repository.findByName(name, paging);
        }
        else {
            pageUser = repository.findAll(paging);
        }

        if (pageUser.getContent().isEmpty()) {
            throw new UserNotFoundException();
        }
        return pageUser.getContent();
    }

    @Operation(
            summary = "Obtener un usuario por su ID",
            description = "Obtiene un usuario especificando su ID de GitHub",
            tags = { "users", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado", content = { @Content(schema = @Schema(implementation = User.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description="Usuario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}")
    public User findOne(@Parameter(description = "ID de GitHub del usuario que se desea obtener") @PathVariable String id) throws UserNotFoundException {
        Optional<User> user = repository.findById(id);
        if (!user.isPresent()) {
            throw new UserNotFoundException();
        }
        return user.get();
    }

    @Operation(
            summary = "Crear un nuevo usuario",
            description = "Crea un nuevo usuario. Nota: La ingesta de payload ya maneja la creación/actualización de usuarios únicos.",
            tags = { "users", "post" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente", content = { @Content(schema = @Schema(implementation = User.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "400", description="Solicitud inválida", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public User create(@Valid @RequestBody User user) {
        return repository.save(user);
    }

    @Operation(
            summary = "Actualizar un usuario",
            description = "Actualiza un usuario existente especificando su ID de GitHub",
            tags = { "users", "put" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario actualizado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{id}")
    public void update(@Valid @RequestBody User updatedUser, @Parameter(description = "ID de GitHub del usuario a actualizar") @PathVariable String id) throws UserNotFoundException {
        if (!repository.existsById(id)) {
            throw new UserNotFoundException();
        }
        User putUser = new User(id, updatedUser.getUsername(), updatedUser.getName(), updatedUser.getAvatarUrl(), updatedUser.getWebUrl(), updatedUser.getAuthoredComments(), updatedUser.getAuthoredIssues(), updatedUser.getAssignedIssues());
        repository.save(putUser);
    }

    @Operation(
            summary = "Eliminar un usuario",
            description = "Elimina un usuario existente especificando su ID de GitHub",
            tags = { "users", "delete" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "400", description = "Solicitud incorrecta", content = { @Content(schema = @Schema()) }),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@Parameter(description = "ID de GitHub del usuario a eliminar") @PathVariable String id) throws UserNotFoundException {
        if (!repository.existsById(id)) {
            throw new UserNotFoundException();
        }
        repository.deleteById(id);
    }

    @Operation(
            summary = "Obtener comentarios autorizados por un usuario",
            description = "Obtiene una lista de comentarios autorizados por un usuario específico por su ID de GitHub",
            tags = { "users", "comments", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comentarios encontrados", content = { @Content(schema = @Schema(implementation = Comment.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}/authoredComments")
    public List<Comment> findAuthoredCommentsByUserId(@Parameter(description = "ID de GitHub del usuario del que se desean obtener los comentarios autorizados") @PathVariable String id) throws UserNotFoundException {
        Optional<User> user = repository.findById(id);
        if (!user.isPresent()) {
            throw new UserNotFoundException();
        }
        return user.get().getAuthoredComments();
    }

    @Operation(
            summary = "Obtener issues autorizados por un usuario",
            description = "Obtiene una lista de issues autorizados por un usuario específico por su ID de GitHub",
            tags = { "users", "issues", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Issues encontrados", content = { @Content(schema = @Schema(implementation = Issue.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}/authoredIssues")
    public List<Issue> findAuthoredIssuesByUserId(@Parameter(description = "ID de GitHub del usuario del que se desean obtener los issues autorizados") @PathVariable String id) throws UserNotFoundException {
        Optional<User> user = repository.findById(id);
        if (!user.isPresent()) {
            throw new UserNotFoundException();
        }
        return user.get().getAuthoredIssues();
    }

    @Operation(
            summary = "Obtener issues asignados a un usuario",
            description = "Obtiene una lista de issues asignados a un usuario específico por su ID de GitHub",
            tags = { "users", "issues", "get" }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Issues encontrados", content = { @Content(schema = @Schema(implementation = Issue.class), mediaType = "application/json") }),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = { @Content(schema = @Schema()) })
    })
    @GetMapping("/{id}/assignedIssues")
    public List<Issue> findAssignedIssuesByUserId(@Parameter(description = "ID de GitHub del usuario al que se desean obtener los issues asignados") @PathVariable String id) throws UserNotFoundException {
        Optional<User> user = repository.findById(id);
        if (!user.isPresent()) {
            throw new UserNotFoundException();
        }
        return user.get().getAssignedIssues();
    }
}
