package in.ryadav.billingsoftware.service.serviceimpl;

import in.ryadav.billingsoftware.entity.UserEntity;
import in.ryadav.billingsoftware.io.UserRequest;
import in.ryadav.billingsoftware.io.UserResponse;
import in.ryadav.billingsoftware.repository.UserRepo;
import in.ryadav.billingsoftware.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepo repo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(UserRequest request) {
        UserEntity newUser=convertToEntity(request);
        newUser=repo.save(newUser);
        return convertToResponse(newUser);
    }

    private UserEntity convertToEntity(UserRequest request) {
        return UserEntity.builder()
                .userId(UUID.randomUUID().toString())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole().toUpperCase())
                .name(request.getName())
                .build();
    }

    private UserResponse convertToResponse(UserEntity newUser) {
        return UserResponse.builder()
                .name(newUser.getName())
                .email(newUser.getEmail())
                .role(newUser.getRole())
                .createdAt(newUser.getCreatedAt())
                .upadatedAt(newUser.getUpdatedAt())
                .userId(newUser.getUserId())
                .build();

    }

    @Override
    public String getUserRole(String email) {
        UserEntity existingUser=repo.findByEmail(email)
                .orElseThrow(()->new UsernameNotFoundException("user not found for the email:"+email));
        return existingUser.getRole();
    }

    @Override
    public List<UserResponse> readUsers() {
        return repo.findAll().stream()
                .map(user->convertToResponse(user))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteUser(String id) {
        UserEntity existingUser=repo.findByUserId(id)
                .orElseThrow(()->new UsernameNotFoundException("User not found"));
        repo.delete(existingUser);

    }
}
