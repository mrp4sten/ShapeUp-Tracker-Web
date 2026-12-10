package com.mrp4sten.shapeup.framework.adapters.in.rest.account;

import com.mrp4sten.shapeup.application.ports.in.UserUseCase;
import com.mrp4sten.shapeup.framework.adapters.in.rest.api.AccountApi;
import com.mrp4sten.shapeup.framework.adapters.in.rest.mapper.MemberRestMapper;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AccountController implements AccountApi {

    private final UserUseCase users;

    @Override
    public Response getCurrentUser() {
        return Response.ok(MemberRestMapper.toResponse(users.me())).build();
    }
}
