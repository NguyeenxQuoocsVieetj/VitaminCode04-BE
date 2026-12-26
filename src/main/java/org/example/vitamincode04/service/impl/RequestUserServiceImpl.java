package org.example.vitamincode04.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.vitamincode04.entity.RequestOfUser;
import org.example.vitamincode04.exception.BadRequestException;
import org.example.vitamincode04.exception.NotFoundException;
import org.example.vitamincode04.mapper.RequestOfUserMapper;
import org.example.vitamincode04.service.RequestUserService;
import org.springframework.stereotype.Service;

import java.sql.ClientInfoStatus;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestUserServiceImpl implements RequestUserService {

    private final RequestOfUserMapper reqOfUserMapper;
    private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    @Override
    public List<RequestOfUser> getAllRequestOfUsers() {
        return reqOfUserMapper.selectRequestOfUsers();
    }

    @Override
    public List<RequestOfUser> getRequestUserFindByEmail(String email) {
        List<RequestOfUser> result = reqOfUserMapper.selectRequestOfUserFindByEmail(email);
        if (result.isEmpty())
            throw new NotFoundException("Không tìm thấy Request");
        return result;
    }

    @Override
    public List<RequestOfUser> getRequestOfUserFindByQuestion(String question) {
        List<RequestOfUser> result = reqOfUserMapper.selectRequestOfUserFindByQuestion(question);
        if (result.isEmpty())
            throw new NotFoundException("Không tìm thấy Request");
        return result;
    }

    @Override
    public RequestOfUser getRequestOfUserFinById(int id) {
        RequestOfUser request = reqOfUserMapper.selectRequestOfUserById(id);
        if (request == null)
            throw new NotFoundException("Không tìm thấy Request id = " + id);
        return request;
    }

    @Override
    public RequestOfUser updateRequestOfUser(RequestOfUser requestEntity) {
        validateRequest(requestEntity);
        reqOfUserMapper.updateRequestOfUser(requestEntity);
        return reqOfUserMapper.selectRequestOfUserById(requestEntity.getId());
    }

    @Override
    public RequestOfUser insertRequestOfUser(RequestOfUser requestEntity) {
        validateRequest(requestEntity);
        requestEntity.setId(null);
        int result = reqOfUserMapper.insertRequestOfUser(requestEntity);
        if (result > 0)
            return requestEntity;
        throw new RuntimeException("Thêm mới dữ liệu thất bại");
    }

    @Override
    public RequestOfUser deleteReqOfUserById(int id) {
        RequestOfUser request = reqOfUserMapper.selectRequestOfUserById(id);
        reqOfUserMapper.deleteRequestOfUser(id);
        return request;
    }

    private void validateRequest(RequestOfUser request) {
        if (request == null) {
            throw new BadRequestException("Dữ liệu Request không được để trống");
        }
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new BadRequestException("UserName không được để trống");
        }
        if (request.getEmail() == null || !request.getEmail().matches(EMAIL_REGEX)) {
            throw new BadRequestException("Email không hợp lệ");
        }
        if (request.getQuestion() == null || request.getQuestion().isBlank()) {
            throw new BadRequestException("Question không được để trống");
        }
    }
}
