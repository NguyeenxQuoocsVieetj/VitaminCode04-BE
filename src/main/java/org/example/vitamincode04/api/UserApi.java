package org.example.vitamincode04.api;

import lombok.RequiredArgsConstructor;
import org.example.vitamincode04.dto.ApiResponse;
import org.example.vitamincode04.entity.UserEntity;
import org.example.vitamincode04.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserApi {

    private final UserService userSer;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserEntity>>> doGetAllUserProfile(){
        return ResponseEntity.ok(ApiResponse.success(userSer.getAllUser()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<UserEntity>> doGetUserProfileByUserName(@RequestParam String username){
        return ResponseEntity.ok(ApiResponse.success(userSer.getUserByUserName(username)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserEntity>> doPostUserProfile(@RequestBody UserEntity entity){
        UserEntity result = userSer.createUser(entity);
        return ResponseEntity.status(HttpStatus.CREATED)
                            .body(ApiResponse.success(
                                    200,
                                    "Tạo mới thành công",
                                    result)
                            );
    }

    @PutMapping
    public ResponseEntity<ApiResponse<UserEntity>> doPutUserProfile(@RequestBody UserEntity entity){
        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Chỉnh Sửa user " + entity.getUsername() + " thành công",
                        userSer.updateUser(entity)
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<UserEntity>> doDeleteUserProfile(@PathVariable Integer id){
        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Xóa thành công user id = " + id,
                        userSer.deleteUserById(id)
                )
        );
    }

}
