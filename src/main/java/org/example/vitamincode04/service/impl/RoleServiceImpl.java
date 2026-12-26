package org.example.vitamincode04.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.vitamincode04.entity.RoleEntity;
import org.example.vitamincode04.exception.BadRequestException;
import org.example.vitamincode04.exception.NotFoundException;
import org.example.vitamincode04.mapper.RoleMapper;
import org.example.vitamincode04.service.RoleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleUserMapper;

    @Override
    public List<RoleEntity> getAllRoleUser() {
        return roleUserMapper.selectAllRoleUser();
    }

    @Override
    public RoleEntity getRoleUserByName(String role_name) {
        if (role_name == null) {
            throw new NotFoundException("RoleName không được để trống");
        }
        return roleUserMapper.selectRoleUserByName(role_name);
    }

    @Override
    @Transactional
    public RoleEntity createNewRole(RoleEntity roleEntity) {
        validateRole(roleEntity);
        roleEntity.setId(null);
        int result = roleUserMapper.createRole(roleEntity);
        if (result > 0)
            return roleEntity;
        throw new RuntimeException("Tạo Role mới thất bại");
    }

    @Override
    @Transactional
    public RoleEntity updateRole(RoleEntity roleEntity) {
        validateRole(roleEntity);
        getRoleById(roleEntity.getId());
        roleEntity.setId(roleEntity.getId());
        roleUserMapper.updateRole(roleEntity);
        return roleUserMapper.selectRoleById(roleEntity.getId());
    }

    @Override
    @Transactional
    public RoleEntity deleteById(Integer id) {
        RoleEntity existing = getRoleById(id);
        roleUserMapper.deleteById(id);
        return existing;
    }

    @Override
    @Transactional
    public RoleEntity getRoleById(int id) {
        RoleEntity result = roleUserMapper.selectRoleById(id);
        if (result != null) {
            return result;
        }
        throw new NotFoundException("Không tìm thấy Role với id = " + id);
    }

    private void validateRole(RoleEntity role) {
        if (role == null) {
            throw new BadRequestException("Dữ liệu role không được để trống");
        }

        if (role.getRole_name() == null || role.getRole_name().isBlank()) {
            throw new BadRequestException("RoleName không được để trống");
        }
    }
}
