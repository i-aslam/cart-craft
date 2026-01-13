package service.user;

import dto.UserDto;
import exceptions.AlreadyExistsException;
import exceptions.ResourceNotFoundException;
import model.User;
import repository.UserRepository;
import request.CreateUserRequest;
import request.UserUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService {

    private final UserRepository users;

    @Override
    public User getUserById(Long userId) {
        return users.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public User createUser(CreateUserRequest request) {
        return Optional.of(request)
                .filter(r -> !users.existsByEmail(r.getEmail()))
                .map(r -> {
                    User u = new User();
                    u.setEmail(r.getEmail());
                    u.setGivenName(r.getGivenName());
                    u.setFamilyName(r.getFamilyName());

                    // For practice: store directly. Later you can hash it.
                    u.setPasswordHash(r.getPassword());

                    return users.save(u);
                })
                .orElseThrow(() -> new AlreadyExistsException("Email already exists: " + request.getEmail()));
    }

    @Override
    public User updateUser(UserUpdateRequest request, Long userId) {
        User existing = getUserById(userId);

        if (request.getGivenName() != null) existing.setGivenName(request.getGivenName());
        if (request.getFamilyName() != null) existing.setFamilyName(request.getFamilyName());

        return users.save(existing);
    }

    @Override
    public void deleteUser(Long userId) {
        users.findById(userId).ifPresentOrElse(
                users::delete,
                () -> { throw new ResourceNotFoundException("User not found"); }
        );
    }

    @Override
    public UserDto convertUserToDto(User user) {
        return UserDto.builder()
                .userId(user.getId())
                .givenName(user.getGivenName())
                .familyName(user.getFamilyName())
                .emailAddress(user.getEmail())
                .activeCart(null)      // you can fill these later if you want
                .orderHistory(null)
                .build();
    }
}
