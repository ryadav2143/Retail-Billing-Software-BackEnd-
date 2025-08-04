package in.ryadav.billingsoftware.controller;

import in.ryadav.billingsoftware.io.AuthRequest;
import in.ryadav.billingsoftware.io.AuthResponse;
import in.ryadav.billingsoftware.service.UserService;
import in.ryadav.billingsoftware.service.serviceimpl.AppUserDetailService;
import in.ryadav.billingsoftware.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final AppUserDetailService appUserDetailService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    private AuthResponse login(@RequestBody AuthRequest requests) throws Exception {
        authenticate(requests.getEmail(),requests.getPassword());
        final UserDetails userDetails=appUserDetailService.loadUserByUsername(requests.getEmail());
        final String jwtToken=jwtUtil.generateToken(userDetails);
        String role= userService.getUserRole(requests.getEmail());
        return new AuthResponse(requests.getEmail(),role,jwtToken);
    }

    private void authenticate(String email, String password) throws Exception {
        try{
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email,password));

        }catch (DisabledException e) {
            throw new Exception("User Disabled");
        }
        catch (BadCredentialsException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"email or password is incorrect");

        }
    }


    @PostMapping("/encode")
    public String encodePassword(@RequestBody Map<String,String> request){
        return passwordEncoder.encode(request.get("password"));
    }
}
