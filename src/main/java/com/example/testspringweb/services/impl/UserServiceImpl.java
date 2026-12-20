package com.example.testspringweb.services.impl;

import com.example.testspringweb.common.ActionUser;
import com.example.testspringweb.common.CommonConstant;
import com.example.testspringweb.dto.UserDTORequest;
import com.example.testspringweb.dto.UserDTOResponse;
import com.example.testspringweb.exption.InvalidException;
import com.example.testspringweb.models.Role;
import com.example.testspringweb.models.User;
import com.example.testspringweb.models.UserPrinciple;
import com.example.testspringweb.repository.UserRepository;
import com.example.testspringweb.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;


@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserDTOResponse register(User userRequest) {
        String username = StringUtils.trimToEmpty(userRequest.getUsername());
        if (username.length() < 3 || username.length() > 60) {
            throw new InvalidException("Tên đăng nhập phải từ 3 đến 60 kí tự");
        }
        if (Objects.nonNull(userRepository.findUserByUsername(username))) {
            throw new InvalidException("Tên đăng nhập đã tồn tại");
        }
        if (StringUtils.isBlank(userRequest.getFullName())) {
            throw new InvalidException("Họ tên không được để trống");
        }
        validateProfile(userRequest.getFullName(), userRequest.getPhone(), userRequest.getEmail());
        userRequest.setUsername(username);
        userRequest.setFullName(userRequest.getFullName().trim());
        userRequest.setCreatedAt(new Date());
        userRequest.setUuid(UUID.randomUUID().toString());
        User user = userRepository.save(userRequest);
        UserDTOResponse userDTOResponse = new UserDTOResponse();
        BeanUtils.copyProperties(user, userDTOResponse);
        return userDTOResponse;
    }

    private void validateProfile(String fullName, String phone, String email) {
        if (StringUtils.length(fullName) > 100) {
            throw new InvalidException("Họ tên tối đa 100 kí tự");
        }
        if (StringUtils.length(phone) > 20) {
            throw new InvalidException("Số điện thoại tối đa 20 kí tự");
        }
        if (StringUtils.length(email) > 100) {
            throw new InvalidException("Email tối đa 100 kí tự");
        }
    }

    @Override
    public UserDTOResponse updateUser(UserDTORequest userDTORequest) {
        log.info("bắt đầu vào hàm updateUser");
        Optional<User> optionalUser = userRepository.findById(userDTORequest.getId());
        if (optionalUser.isEmpty()) {
            log.error("optionalUser: {}", optionalUser);
            throw new InvalidException("Không tìm thấy người dùng");
        }
        validateProfile(userDTORequest.getFullName(), userDTORequest.getPhone(), userDTORequest.getEmail());
        if (!Objects.equals(optionalUser.get().getEmail(), userDTORequest.getEmail())) {
            optionalUser.get().setEmail(userDTORequest.getEmail());
            optionalUser.get().setUpdatedAt(new Date());
        }
        if (!Objects.equals(optionalUser.get().getPhone(), userDTORequest.getPhone())) {
            optionalUser.get().setPhone(userDTORequest.getPhone());
            optionalUser.get().setUpdatedAt(new Date());
        }
        if (StringUtils.isNotBlank(userDTORequest.getFullName())
                && !Objects.equals(optionalUser.get().getFullName(), userDTORequest.getFullName())) {
            optionalUser.get().setFullName(userDTORequest.getFullName().trim());
            optionalUser.get().setUpdatedAt(new Date());
        }
        User user = userRepository.save(optionalUser.get());
        UserDTOResponse userDTOResponse = new UserDTOResponse();
        BeanUtils.copyProperties(user, userDTOResponse);
        return userDTOResponse;
    }

    @Override
    public void changePassword(UserDTORequest userDTORequest) {
        Optional<User> userOptional = userRepository.findById(userDTORequest.getId());
        if (userOptional.isEmpty()) {
            throw new InvalidException("Không tìm thấy người dùng");
        }
        userOptional.get().setPassword(userDTORequest.getPassword());
        userOptional.get().setConfirmPassword(userDTORequest.getConfirmNewPassword());
        userOptional.get().setUpdatedAt(new Date());
        userRepository.save(userOptional.get());
    }

    @Override
    public void validateChangePassword(UserDTORequest userDTORequest) {
        if (Objects.isNull(userDTORequest.getId())) {
            throw new InvalidException("Không tìm thấy người dùng");
        }
        if (StringUtils.isEmpty(userDTORequest.getPassword())) {
            throw new InvalidException("Bạn chưa điền mật khẩu cũ");
        }
        if (StringUtils.isEmpty(userDTORequest.getNewPassword())) {
            throw new InvalidException("Bạn chưa điền mật khẩu mới");
        }
        int newPasswordLength = userDTORequest.getNewPassword().length();
        if (newPasswordLength < 6 || newPasswordLength > 32) {
            throw new InvalidException("Mật khẩu mới phải từ 6 đến 32 kí tự");
        }
        if (StringUtils.isEmpty(userDTORequest.getConfirmNewPassword())) {
            throw new InvalidException("Bạn chưa điền xác nhận mật khẩu mới");
        }
        if (!userDTORequest.getNewPassword().equals(userDTORequest.getConfirmNewPassword())) {
            throw new InvalidException("Xác nhận mật khẩu mới không khớp");
        }
    }

    @Override
    public UserDTOResponse getDetailUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new InvalidException("Không tìm thấy người dùng");
        }
        UserDTOResponse userDTOResponse = new UserDTOResponse();
        BeanUtils.copyProperties(user.get(), userDTOResponse);
        return userDTOResponse;
    }

    @Override
    public String getUsername(Long userId) {
        return userRepository.findUsernameById(userId)
                .orElseThrow(() -> new InvalidException("Không tìm thấy người dùng"));
    }

    @Override
    public void requireUserExists(Long userId) {
        if (userId == null || !userRepository.existsById(userId)) {
            throw new InvalidException("Không tìm thấy người dùng");
        }
    }

    @Override
    public UserPrinciple loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findUserByUsername(username);
        if (Objects.nonNull(user)) {
            UserPrinciple userPrinciple = new UserPrinciple();
            userPrinciple.setId(user.getId());
            userPrinciple.setUsername(user.getUsername());
            userPrinciple.setPassword(user.getPassword());
            userPrinciple.setStatus(user.getStatus());

            Set<Role> roleSet = user.getRoles();
            List<SimpleGrantedAuthority> simpleGrantedAuthorityList = new ArrayList<>();

            for (Role role : roleSet) {
                SimpleGrantedAuthority simpleGrantedAuthority = new SimpleGrantedAuthority(role.getName());
                simpleGrantedAuthorityList.add(simpleGrantedAuthority);
            }
            userPrinciple.setRoles(simpleGrantedAuthorityList);
            return userPrinciple;
        }
        return null;
    }

    public void checkUserInActive(UserPrinciple userPrinciple) {
        if (userPrinciple.getStatus().equals(CommonConstant.INACTIVE)) {
            throw new InvalidException("Tài khoản của bạn hiện đã bị khóa vui lòng liên hệ admin@gmail.com");
        }
    }

    @Override
    public List<UserDTOResponse> getAllUser(Long idAdmin, String searchText) {
        checkAdmin(idAdmin);
        List<User> users;
        if (StringUtils.isBlank(searchText)) {
            users = userRepository.findAll();
        } else {
            users = userRepository.findAllUser(searchText.trim());
        }
        List<UserDTOResponse> userDTOResponseList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(users)) {
            for (User value : users) {
                if (!idAdmin.equals(value.getId())) {
                    UserDTOResponse userDTOResponse = new UserDTOResponse();
                    BeanUtils.copyProperties(value, userDTOResponse);
                    userDTOResponseList.add(userDTOResponse);
                }
            }
        }
        return userDTOResponseList;
    }

    @Override
    public void actionUser(Long idAdmin, String action, Long idUser) {
        checkAdmin(idAdmin);
        Optional<User> userOptional = userRepository.findById(idUser);
        if (userOptional.isEmpty()) {
            throw new InvalidException("Người dùng không tồn tại");
        }
        if (ActionUser.ACTIVE_USER.equals(action)) {
            if (CommonConstant.ACTIVE.equals(userOptional.get().getStatus())) {
                return;
            }
            userOptional.get().setStatus(CommonConstant.ACTIVE);
            userRepository.save(userOptional.get());
        }
        if (ActionUser.INACTIVE_USER.equals(action)) {
            if (CommonConstant.INACTIVE.equals(userOptional.get().getStatus())) {
                return;
            }
            userOptional.get().setStatus(CommonConstant.INACTIVE);
            userRepository.save(userOptional.get());
        }
    }

    public void checkAdmin(Long idAdmin) {
        Optional<User> userOptional = userRepository.findById(idAdmin);
        if (userOptional.isEmpty()) {
            throw new InvalidException("Người dùng không tồn tại");
        }
        Set<Role> roles = userOptional.get().getRoles();
        for (Role role : roles) {
            if (role.getName().equals("ADMIN")) {
                return;
            }
        }
        throw new InvalidException("Không phải admin");
    }
}
