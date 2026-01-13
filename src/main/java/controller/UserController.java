package controller;

import dto.UserDto;
import exceptions.AlreadyExistsException;
import exceptions.ResourceNotFoundException;
import model.User;
import request.CreateUserRequest;
import request.UserUpdateRequest;
import response.ApiResponse;
import service.user.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/users")
public class UserController {

    private final IUserService users;

    // GET /api/v1/users/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> fetch(@PathVariable Long id) {
        try {
            User entity = users.getUserById(id);
            UserDto dto = users.convertUserToDto(entity);
            return ResponseEntity.ok(new ApiResponse("User retrieved", dto));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    // POST /api/v1/users
    @PostMapping
    public ResponseEntity<ApiResponse> register(@RequestBody CreateUserRequest payload) {
        try {
            User created = users.createUser(payload);
            UserDto dto = users.convertUserToDto(created);

            // returning id is handy for clients
            return ResponseEntity.ok(new ApiResponse("User created", Map.of("user", dto)));
        } catch (AlreadyExistsException e) {
            return ResponseEntity.status(CONFLICT).body(new ApiResponse(e.getMessage(), null));
        }
    }

    // PUT /api/v1/users/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> revise(@PathVariable Long id, @RequestBody UserUpdateRequest changes) {
        try {
            User updated = users.updateUser(changes, id);
            UserDto dto = users.convertUserToDto(updated);
            return ResponseEntity.ok(new ApiResponse("User updated", dto));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
