package com.example.testspringweb.controller;

import com.example.testspringweb.auth.JWTService;
import com.example.testspringweb.auth.JwtResponse;
import com.example.testspringweb.common.CommonConstant;
import com.example.testspringweb.dto.LoginRequest;
import com.example.testspringweb.dto.UserDTORequest;
import com.example.testspringweb.dto.UserDTOResponse;
import com.example.testspringweb.exption.InvalidException;
import com.example.testspringweb.models.Role;
import com.example.testspringweb.models.User;
import com.example.testspringweb.models.UserPrinciple;
import com.example.testspringweb.repository.RoleRepository;
import com.example.testspringweb.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private final AuthenticationManager authenticationManager;

    private final PasswordEncoder passwordEncoder;

    private final RoleRepository roleRepository;

    private final JWTService jwtService;

    @PostMapping("/register")
    public ResponseEntity<Object> createUser(@RequestBody User user) {
        String password = user.getPassword();
        if (password == null || password.length() < 6 || password.length() > 32) {
            throw new InvalidException("Mật khẩu phải từ 6 đến 32 kí tự");
        }
        if (!password.equals(user.getConfirmPassword())) {
            throw new InvalidException("Xác nhận mật khẩu không khớp");
        }
        Set<Role> roles = new HashSet<>();
        Role role = (user.getRoles() != null) ?
                roleRepository.findByName(CommonConstant.ROLE_ADMIN)
                : roleRepository.findByName(CommonConstant.ROLE_USER);
        roles.add(role);
        user.setRoles(roles);
        user.setStatus(CommonConstant.ACTIVE);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return new ResponseEntity<>(userService.register(user), HttpStatus.CREATED);
    }

    @PutMapping("/updateUser")
    public ResponseEntity<Object> updateUser(@RequestBody UserDTORequest dtoRequest) {
        UserDTOResponse userDTOResponse = userService.updateUser(dtoRequest);
        return new ResponseEntity<>(userDTOResponse, HttpStatus.OK);
    }

    @PutMapping("/changePassword")
    public ResponseEntity<Object> changePassword(@RequestBody UserDTORequest dtoRequest) {
        userService.validateChangePassword(dtoRequest);
        UserDTOResponse user = userService.getDetailUser(dtoRequest.getId());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getUsername(), dtoRequest.getPassword()));
        } catch (Exception e) {
            throw new InvalidException("Mật khẩu cũ không đúng");
        }
        String encodedNewPassword = passwordEncoder.encode(dtoRequest.getNewPassword());
        dtoRequest.setPassword(encodedNewPassword);
        dtoRequest.setConfirmNewPassword(encodedNewPassword);
        userService.changePassword(dtoRequest);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/getDetailUser")
    public ResponseEntity<Object> getDetailUser(@RequestParam Long idUser) {
        UserDTOResponse userDTOResponse = userService.getDetailUser(idUser);
        return new ResponseEntity<>(userDTOResponse, HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody @Valid LoginRequest loginRequest, BindingResult errors) {
        if (errors.hasErrors()) {
            Map<String, String> map = new HashMap<>();
            List<FieldError> list = errors.getFieldErrors();
            for (FieldError fieldError : list) {
                map.put(fieldError.getField(), fieldError.getDefaultMessage());
            }
            return new ResponseEntity<>(map, HttpStatus.BAD_REQUEST);
        }
        try {
            Authentication authentication = authenticationManager.authenticate
                    (new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            throw new InvalidException("Tài khoản hoặc mật khẩu không đúng");
        }
        UserPrinciple userPrinciple = userService.loadUserByUsername(loginRequest.getUsername());
        userService.checkUserInActive(userPrinciple);
        String jwt = jwtService.generateToken(userPrinciple);
        JwtResponse jwtResponse = new JwtResponse();
        jwtResponse.setId(userPrinciple.getId());
        jwtResponse.setToken(jwt);
        jwtResponse.setRoles(userPrinciple.getAuthorities());
        jwtResponse.setUsername(userPrinciple.getUsername());
        return new ResponseEntity<>(jwtResponse, HttpStatus.OK);
    }
}
