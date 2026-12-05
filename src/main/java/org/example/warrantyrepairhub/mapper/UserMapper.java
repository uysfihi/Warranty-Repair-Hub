package org.example.warrantyrepairhub.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.warrantyrepairhub.pojo.dto.UserProfileDTO;
import org.example.warrantyrepairhub.pojo.entity.User;

@Mapper
public interface UserMapper {
    void addUser(User user);

    User getUserByUsernameOrEmail(User user);

    User getUserByUsername(String username);

    UserProfileDTO getUserById(Long id);

    String getUserPasswordById(Long id);

    int updatePassword(@Param("id") Long id, @Param("password") String newPassword);
}
