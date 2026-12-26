package org.example.vitamincode04.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.vitamincode04.entity.UserEntity;
import org.example.vitamincode04.exception.BadRequestException;
import org.example.vitamincode04.exception.NotFoundException;
import org.example.vitamincode04.mapper.UserMapper;
import org.example.vitamincode04.service.UserService;
import org.hibernate.annotations.NotFound;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    @Override
    public List<UserEntity> getAllUser() {
        return userMapper.selectAllUser();
    }

    @Override
    public UserEntity getUserByUserName(String username) {
        return userMapper.selectUserByUserName(username);
    }

    @Override
    @Transactional
    public UserEntity createUser(UserEntity userProfile) {
        validateUser(userProfile);
        userProfile.setId(null);
        int result = userMapper.insertUser(userProfile);
        if(result > 0) return userMapper.selectUserById(userProfile.getId());
        throw new RuntimeException("Tạo mới thất bại");
    }

    @Override
    @Transactional
    public UserEntity updateUser(UserEntity userProfile) {
        validateUser(userProfile);
        getUserById(userProfile.getId());
        userMapper.updateUser(userProfile);
        return userMapper.selectUserById(userProfile.getId());
    }

    @Override
    @Transactional
    public UserEntity deleteUserById(Integer id) {
        UserEntity user = getUserById(id);
        userMapper.deleteUserById(id);
        return user;
    }

    @Override
    public UserEntity getUserById(int id) {
        UserEntity user = userMapper.selectUserById(id);
        if (user == null) throw new NotFoundException("Không tìm thấy user id = " + id);
        return user;
    }

    private void validateUser(UserEntity user) {
        if (user == null) {
            throw new BadRequestException("Chưa nhập User");
        }

        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new BadRequestException("Username không được để trống");
        }

        if (user.getEmail() == null || !user.getEmail().matches(EMAIL_REGEX)) {
            throw new BadRequestException("Emil không hợp lệ");
        }

        if (user.getRole() == null || user.getRole().getId() == null) {
            throw new BadRequestException("Role.id không được để trống");
        }
    }
}
