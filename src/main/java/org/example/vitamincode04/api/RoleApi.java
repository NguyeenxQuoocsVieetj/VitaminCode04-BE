package org.example.vitamincode04.api;

import lombok.RequiredArgsConstructor;
import org.example.vitamincode04.dto.ApiResponse;
import org.example.vitamincode04.entity.RoleEntity;
import org.example.vitamincode04.service.RoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class RoleApi {
    private final RoleService roleUserSer;

    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<RoleEntity>>> doGetAllRoleUser(){
        return ResponseEntity.ok(ApiResponse.success(roleUserSer.getAllRoleUser()));
    }

    @GetMapping("/roles/search")
    public ResponseEntity<ApiResponse<RoleEntity>> doGetRoleUserByName(@RequestParam String roleName){
        return ResponseEntity.ok(ApiResponse.success(roleUserSer.getRoleUserByName(roleName)));
    }

    @GetMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<RoleEntity>> doGetRoleById(@PathVariable("id") int id){
        return ResponseEntity.ok(ApiResponse.success(roleUserSer.getRoleById(id)));
    }

    @PostMapping("/roles")
    public ResponseEntity<ApiResponse<RoleEntity>> doPostRoleEntity(@RequestBody RoleEntity roleEntity){
        RoleEntity saveRole = roleUserSer.createNewRole(roleEntity);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(200, "Tạo mới role " + roleEntity.getRole_name() + " thành công",saveRole));
    }

    @PutMapping("/roles")
    public ResponseEntity<ApiResponse<RoleEntity>> doPutRoleEntity(@RequestBody RoleEntity roleEntity){
        return ResponseEntity.ok(ApiResponse.success(200, "Chỉnh sửa role " + roleEntity.getRole_name() + " thành công", roleUserSer.updateRole(roleEntity)));
    }

    @DeleteMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<RoleEntity>> doDeleteRoleEntity(@PathVariable Integer id){

        return ResponseEntity.ok(
                ApiResponse.success(200, "Xóa thành công role " + id, roleUserSer.deleteById(id))
        );
    }

}
