package com.daka.rocher.controller;

import com.daka.rocher.dto.ApiResponseBuilder;
import com.daka.rocher.dto.CreateUserDTO;
import com.daka.rocher.dto.UpdateUserDTO;
import com.daka.rocher.dto.UserResponseDTO;
import com.daka.rocher.exception.EmailNotUniqueException;
import com.daka.rocher.hateoas.DeleteResponse;
import com.daka.rocher.hateoas.UserResource;
import com.daka.rocher.mappers.UserMapper;
import com.daka.rocher.enums.RoleName;
import com.daka.rocher.enums.State;
import com.daka.rocher.security.models.User;
import com.daka.rocher.security.repository.UserRepository;
import com.daka.rocher.service.UserService;
import com.daka.rocher.specification.UserSpecifications;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping(path = "/api/users", produces = "application/json; charset=UTF-8")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPERUSER')")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ApiResponseBuilder apiResponseBuilder;

    @PostMapping
    @Operation(
            summary = "Create a new user",
            description = "Creates a new user with the provided details. Requires ADMIN role.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "User creation details",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = CreateUserDTO.class),
                            examples = @ExampleObject(
                                    value = "{\"firstName\": \"John\", \"paternalLastName\": \"Doe\", \"email\": \"john.doe@example.com\", \"role\": \"USER\"}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User created successfully",
                    content = @Content(schema = @Schema(implementation = UserResource.class))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input or email already in use",
                    content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - Requires ADMIN role")
    })
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserDTO registrationDto,
                                        HttpServletRequest request) {
        try {
            User newUser = userService.create(registrationDto, "");
            UserResponseDTO userDto = userMapper.toUserWithPrivilegesDTO(newUser); // Implement this conversion method

            UserResource resource = new UserResource(userDto);

            // Add self link
            resource.add(linkTo(methodOn(UserController.class).getUserById(newUser.getId())).withSelfRel());

            // Add collection link
            resource.add(linkTo(methodOn(UserController.class).getAllUsers(null, null, null, null,
                    null, null, null, null, null, null)).withRel("users"));

            return ResponseEntity
                    .created(linkTo(methodOn(UserController.class).getUserById(newUser.getId())).toUri())
                    .body(resource);

        } catch (EmailNotUniqueException e) {
            return apiResponseBuilder.buildErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    "error.email.exists",
                    new Object[]{registrationDto.getEmail()},
                    request
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PutMapping
    @Operation(
            summary = "Update an existing user",
            description = "Updates an existing user with the provided details. Requires ADMIN role.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "User update details",
                    required = true,
                    content = @Content(
                            schema = @Schema(implementation = UpdateUserDTO.class),
                            examples = @ExampleObject(
                                    value = "{\"id\": 1, \"email\": \"updated.email@example.com\", \"state\": \"ACTIVE\"}"
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User updated successfully",
                    content = @Content(schema = @Schema(implementation = UserResource.class))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input or email already in use",
                    content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - Requires ADMIN role"),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found")
    })
    public ResponseEntity<?> updateUser(@Valid @RequestBody UpdateUserDTO updateDto, HttpServletRequest request) {
        try {
            User updatedUser = userService.update(updateDto, "");
            UserResponseDTO userDto = userMapper.toUserWithPrivilegesDTO(updatedUser);

            UserResource resource = new UserResource(userDto);

            resource.add(linkTo(methodOn(UserController.class).getUserById(updatedUser.getId())).withSelfRel());
            resource.add(linkTo(methodOn(UserController.class).getAllUsers(null, null, null, null,
                    null, null, null, null, null, null)).withRel("users"));

            return ResponseEntity.ok(resource);

        } catch (EmailNotUniqueException e) {
            return apiResponseBuilder.buildErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    "error.email.exists",
                    new Object[]{updateDto.getEmail()},
                    request
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status",
                            HttpStatus.BAD_REQUEST.value(),
                            "message", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get user by ID",
            description = "Retrieves a user by their ID. Requires ADMIN or SUPERVISOR role.",
            parameters = {
                    @Parameter(
                            name = "id",
                            description = "ID of the user to retrieve",
                            required = true,
                            in = ParameterIn.PATH,
                            schema = @Schema(type = "integer", format = "int64"))
            }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User found",
                    content = @Content(schema = @Schema(implementation = UserResource.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - Requires ADMIN or SUPERVISOR role"),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found")
    })
    public ResponseEntity<UserResource> getUserById(@PathVariable(name = "id") Long id) {
        return userRepository.findById(id)
                .map(user -> {
                    UserResponseDTO userDto = userMapper.toUserWithPrivilegesDTO(user);
                    UserResource resource = new UserResource(userDto);

                    resource.add(linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel());
                    resource.add(linkTo(methodOn(UserController.class).getAllUsers(null, null, null, null,
                            null, null, null, null, null, null)).withRel("users"));

                    return ResponseEntity.ok(resource);
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping
    @Operation(
            summary = "Get all users with filtering and pagination",
            description = "Retrieves a paginated list of users with optional filtering. Requires ADMIN or SUPERVISOR role.",
            parameters = {
                    @Parameter(
                            name = "ids",
                            description = "Filter by multiple user id",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "array")
                    ),
                    @Parameter(
                            name = "firstName",
                            description = "Filter by first name",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "string")
                    ),
                    @Parameter(
                            name = "paternalLastName",
                            description = "Filter by paternal last name",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "string")
                    ),
                    @Parameter(
                            name = "maternalLastName",
                            description = "Filter by maternal last name",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "string")
                    ),
                    @Parameter(
                            name = "phone",
                            description = "Filter by phone number",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "string")
                    ),
                    @Parameter(
                            name = "email",
                            description = "Filter by email",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "string")
                    ),
                    @Parameter(
                            name = "role",
                            description = "Filter by role name",
                            in = ParameterIn.QUERY,
                            schema = @Schema(implementation = RoleName.class)
                    ),
                    @Parameter(
                            name = "state",
                            description = "Filter by user state",
                            in = ParameterIn.QUERY,
                            schema = @Schema(implementation = State.class)
                    ),
                    @Parameter(
                            name = "states",
                            description = "Filter by multiple user states",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "array", implementation = State.class)
                    ),
                    @Parameter(
                            name = "page",
                            description = "Page number (0-based)",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "integer", defaultValue = "0")
                    ),
                    @Parameter(
                            name = "size",
                            description = "Page size",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "integer", defaultValue = "20")
                    ),
                    @Parameter(
                            name = "sort",
                            description = "Sorting criteria (e.g., 'updatedAt,desc')",
                            in = ParameterIn.QUERY,
                            schema = @Schema(type = "string", defaultValue = "updatedAt,desc")
                    )
            }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = PagedModel.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - Requires ADMIN or SUPERVISOR role")
    })
    public ResponseEntity<PagedModel<UserResource>> getAllUsers(
            @RequestParam(name = "ids", required = false) Set<Long> ids,
            @RequestParam(name = "firstName", required = false) String firstName,
            @RequestParam(name = "paternalLastName", required = false) String paternalLastName,
            @RequestParam(name = "maternalLastName", required = false) String maternalLastName,
            @RequestParam(name = "phone", required = false) String phone,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "role", required = false) RoleName role,
            @RequestParam(name = "state", required = false) State state,
            @RequestParam(name = "states", required = false) Set<State> states,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<User> userPage = getFilteredUsers(ids, firstName, paternalLastName, maternalLastName, phone,
                email, role, state, states, pageable);
        List<UserResource> userResources = convertToUserResources(userPage.getContent());

        // Create PagedModel with pagination metadata
        PagedModel<UserResource> pagedModel = PagedModel.of(
                userResources,
                new PagedModel.PageMetadata(
                        userPage.getSize(),
                        userPage.getNumber(),
                        userPage.getTotalElements(),
                        userPage.getTotalPages()
                )
        );

        // Add navigation links
        addPaginationLinks(pagedModel, ids, firstName, paternalLastName, maternalLastName,
                phone, email, role, state, states, userPage);

        return ResponseEntity.ok(pagedModel);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete (deactivate) a user",
            description = "Sets a user's state to inactive. Requires ADMIN role.",
            parameters = {
                    @Parameter(
                            name = "id",
                            description = "ID of the user to deactivate",
                            required = true,
                            in = ParameterIn.PATH,
                            schema = @Schema(type = "integer", format = "int64"))
            }
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User deactivated successfully",
                    content = @Content(schema = @Schema(implementation = DeleteResponse.class))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized"),
            @ApiResponse(
                    responseCode = "403",
                    description = "Forbidden - Requires ADMIN role"),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found")
    })
    public ResponseEntity<DeleteResponse> deleteUser(@PathVariable(name = "id") Long id, HttpServletRequest request) {
        try {
            userService.deleteUser(id, "");

            DeleteResponse response = new DeleteResponse(apiResponseBuilder.getMessage("error.user-inactive"), id);

            // Add HATEOAS links
            response.add(linkTo(methodOn(UserController.class).getAllUsers(null, null, null, null,
                    null, null, null, null, null, null)).withRel("users"));
            response.add(linkTo(methodOn(UserController.class).createUser(null, request)).withRel("create-user"));
            response.add(linkTo(methodOn(UserController.class).getUserById(id)).withRel("deleted-user"));

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private Page<User> getFilteredUsers(Set<Long> ids, String firstName, String paternalLastName, String maternalLastName, String phone,
                                        String email, RoleName role, State state, Set<State> states, Pageable pageable) {
        return userRepository.findAll(
                Specification
                        .where(UserSpecifications.withIds(ids))
                        .and(UserSpecifications.withFirstName(firstName))
                        .and(UserSpecifications.withPaternalLastName(paternalLastName))
                        .and(UserSpecifications.withMaternalLastName(maternalLastName))
                        .and(UserSpecifications.withPhone(phone))
                        .and(UserSpecifications.withEmail(email))
                        .and(UserSpecifications.withRole(role))
                        .and(state != null ? UserSpecifications.withState(state) : UserSpecifications.withStates(states)),
                pageable
        );
    }

    private List<UserResource> convertToUserResources(List<User> users) {
        return users.stream()
                .map(user -> {
                    UserResource resource = new UserResource(userMapper.toUserWithPrivilegesDTO(user));
                    resource.add(linkTo(methodOn(UserController.class)
                            .getUserById(user.getId()))
                            .withSelfRel());
                    return resource;
                })
                .collect(Collectors.toList());
    }

    private void addPaginationLinks(PagedModel<UserResource> pagedModel,
                                    Set<Long> ids,
                                    String firstName,
                                    String paternalLastName,
                                    String maternalLastName,
                                    String phone,
                                    String email,
                                    RoleName role,
                                    State state,
                                    Set<State> states,
                                    Page<User> userPage) {
        Pageable pageable = userPage.getPageable();

        // Self link
        pagedModel.add(linkTo(methodOn(UserController.class)
                .getAllUsers(ids, firstName, paternalLastName, maternalLastName,
                        phone, email, role, state, states, pageable))
                .withSelfRel());

        // Next page link
        if (userPage.hasNext()) {
            pagedModel.add(linkTo(methodOn(UserController.class)
                    .getAllUsers(ids, firstName, paternalLastName, maternalLastName,
                            phone, email, role, state, states, pageable))
                    .withRel("next"));
        }

        // Previous page link
        if (userPage.hasPrevious()) {
            pagedModel.add(linkTo(methodOn(UserController.class)
                    .getAllUsers(ids, firstName, paternalLastName, maternalLastName,
                            phone, email, role, state, states, pageable))
                    .withRel("prev"));
        }

        // First page link
        pagedModel.add(linkTo(methodOn(UserController.class)
                .getAllUsers(ids, firstName, paternalLastName, maternalLastName,
                        phone, email, role, state, states, pageable))
                .withRel("first"));

        // Last page link
        if (userPage.getTotalPages() > 0) {
            pagedModel.add(linkTo(methodOn(UserController.class)
                    .getAllUsers(ids, firstName, paternalLastName, maternalLastName,
                            phone, email, role, state, states, PageRequest.of(userPage.getTotalPages() - 1, userPage.getSize())))
                    .withRel("last"));
        }
    }
}