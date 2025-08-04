package in.ryadav.billingsoftware.service;

import in.ryadav.billingsoftware.io.UserRequest;
import in.ryadav.billingsoftware.io.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(UserRequest request);

    String getUserRole(String email);

    List<UserResponse> readUsers();

    void deleteUser(String id);
}
