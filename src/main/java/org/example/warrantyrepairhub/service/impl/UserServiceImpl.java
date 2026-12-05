package org.example.warrantyrepairhub.service.impl;

import org.example.warrantyrepairhub.exception.BusinessException;
import org.example.warrantyrepairhub.mapper.UserMapper;
import org.example.warrantyrepairhub.pojo.dto.LoginDTO;
import org.example.warrantyrepairhub.pojo.dto.UpdatePasswordDTO;
import org.example.warrantyrepairhub.pojo.dto.UserDTO;
import org.example.warrantyrepairhub.pojo.dto.UserProfileDTO;
import org.example.warrantyrepairhub.pojo.entity.User;
import org.example.warrantyrepairhub.pojo.vo.LoginVO;
import org.example.warrantyrepairhub.service.UserService;
import org.example.warrantyrepairhub.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public LoginVO registerUser(UserDTO userDTO) {
        User user = convertToUser(userDTO);
        User foundUser = userMapper.getUserByUsernameOrEmail(user);

        if (foundUser != null) {
            if(foundUser.getUsername().equals(userDTO.getUsername())) {
                throw new BusinessException("Username already exists");
            }

            if(userDTO.getEmail() != null
                    && !userDTO.getEmail().isBlank()
                    && userDTO.getEmail().equals(foundUser.getEmail())) {
                throw new BusinessException("Email already exists");
            }

        }

        userMapper.addUser(user);

        String token = jwtUtil.generateToken(user.getId());
        return new LoginVO(user.getId(), user.getUsername(), token);

    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        User user = userMapper.getUserByUsername(loginDTO.getUsername());

        if(user == null || !passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("Username or password is incorrect");
        }

        String token = jwtUtil.generateToken(user.getId());

        return new LoginVO(user.getId(), user.getUsername(), token);
    }

    @Override
    public UserProfileDTO getUserProfile(Long userId) {
        UserProfileDTO userProfileDTO = userMapper.getUserById(userId);

        if (userProfileDTO == null) {
            throw new BusinessException("User not found");
        }

        return userProfileDTO;
    }

    @Override
    public void updatePassword(Long userId, UpdatePasswordDTO updatePasswordDTO) {
        // 1. 从数据库获取当前用户加密后的密码
        String currentEncodedPassword = userMapper.getUserPasswordById(userId);

        if (currentEncodedPassword == null) {
            throw new BusinessException("User not found");
        }

        // 2. 校验旧密码 (使用 passwordEncoder.matches 对比明文和密文)
        if (!passwordEncoder.matches(updatePasswordDTO.getOldPassword(), currentEncodedPassword)) {
            throw new BusinessException("Old password doesn't match");
        }

        // 3. 校验新密码不能和旧密码一样 (可选但体验好)
        if (updatePasswordDTO.getOldPassword().equals(updatePasswordDTO.getNewPassword())) {
            throw new BusinessException("New password cannot be the same as the old password");
        }

        // 4. 把新密码加密
        String newEncodedPassword = passwordEncoder.encode(updatePasswordDTO.getNewPassword());

        // 5. 把加密后的新密码传给 Mapper 更新 (注意这里要传两个参数)
        int row = userMapper.updatePassword(userId, newEncodedPassword);

        if(row == 0) {
            throw new BusinessException("Failed to update password, please try again");
        }
    }


    public User convertToUser(UserDTO userDTO) {
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setEmail(userDTO.getEmail());
        return user;
    }
}
