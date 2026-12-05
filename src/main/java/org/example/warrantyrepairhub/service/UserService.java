package org.example.warrantyrepairhub.service;

import jakarta.validation.Valid;
import org.example.warrantyrepairhub.pojo.dto.LoginDTO;
import org.example.warrantyrepairhub.pojo.dto.UpdatePasswordDTO;
import org.example.warrantyrepairhub.pojo.dto.UserDTO;
import org.example.warrantyrepairhub.pojo.dto.UserProfileDTO;
import org.example.warrantyrepairhub.pojo.entity.User;
import org.example.warrantyrepairhub.pojo.vo.LoginVO;

public interface UserService {
    LoginVO registerUser(@Valid UserDTO userDTO);

    LoginVO login(@Valid LoginDTO loginDTO);

    UserProfileDTO getUserProfile(Long userId);

    void updatePassword(Long userId, @Valid UpdatePasswordDTO updatePasswordDTO);
}
