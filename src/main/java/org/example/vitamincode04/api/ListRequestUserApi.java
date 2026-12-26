package org.example.vitamincode04.api;

import lombok.RequiredArgsConstructor;
import org.example.vitamincode04.dto.ApiResponse;
import org.example.vitamincode04.entity.RequestOfUser;
import org.example.vitamincode04.service.RequestUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ListRequestUserApi {
    private final RequestUserService reqUserSer;

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<List<RequestOfUser>>> doGetUserListRequest(){
        return ResponseEntity.ok(ApiResponse.success(reqUserSer.getAllRequestOfUsers()));
    }

    @GetMapping("/requests/search-by-email")
    public ResponseEntity<ApiResponse<List<RequestOfUser>>> doGetRequestOfUserFindByEmail(@RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.success(reqUserSer.getRequestUserFindByEmail(email)));
    }

    @GetMapping("/requests/search-by-question")
    public ResponseEntity<ApiResponse<List<RequestOfUser>>> doGetRequestOfUserFindByQuestion(@RequestParam String question){
        return ResponseEntity.ok(ApiResponse.success(reqUserSer.getRequestOfUserFindByQuestion(question)));
    }

    @PostMapping("/requests")
    public ResponseEntity<ApiResponse<RequestOfUser>> doPostRequestOfUser(@RequestBody RequestOfUser reqOfUser){
        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Tạo mới Request của " + reqOfUser.getUsername() + " thành công",
                        reqUserSer.insertRequestOfUser(reqOfUser))
        );
    }

    @PutMapping("/requests")
    public ResponseEntity<ApiResponse<RequestOfUser>> doPutRequestOfUser(@RequestBody RequestOfUser reqOfUser){
        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Chỉnh sửa thành công Request của " + reqOfUser.getUsername(),
                        reqUserSer.updateRequestOfUser(reqOfUser))
        );
    }

    @DeleteMapping("/requests/{id}")
    public ResponseEntity<ApiResponse<RequestOfUser>> doDeleteRequestOfUser(@PathVariable int id){
        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Xóa thành công Request id = " + id,
                        reqUserSer.deleteReqOfUserById(id))
        );
    }
}
