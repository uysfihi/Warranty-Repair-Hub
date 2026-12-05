package org.example.warrantyrepairhub.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.warrantyrepairhub.common.Result;
import org.example.warrantyrepairhub.pojo.dto.LoginDTO;
import org.example.warrantyrepairhub.pojo.dto.UpdatePasswordDTO;
import org.example.warrantyrepairhub.pojo.dto.UserDTO;
import org.example.warrantyrepairhub.pojo.dto.UserProfileDTO;
import org.example.warrantyrepairhub.pojo.vo.LoginVO;
import org.example.warrantyrepairhub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result registerUser(@Valid @RequestBody UserDTO userDTO) {
        log.info("Register");
        LoginVO loginVO = userService.registerUser(userDTO);
        return Result.success(loginVO);
    }

    @PostMapping("/login")
    public Result login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("Login");
        LoginVO loginVO = userService.login(loginDTO);
        return Result.success(loginVO);
    }

    @GetMapping("/profile")
    public Result getUserProfile(HttpServletRequest httpServletRequest) {
        log.info("Get User Profile");
        Long userId = (Long) httpServletRequest.getAttribute("userId");

        UserProfileDTO userProfileDTO = userService.getUserProfile(userId);
        return Result.success(userProfileDTO);
    }

    @PutMapping("/password")
    public Result updatePassword(@Valid @RequestBody UpdatePasswordDTO updatePasswordDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, updatePasswordDTO);
        return Result.success();
    }
}
