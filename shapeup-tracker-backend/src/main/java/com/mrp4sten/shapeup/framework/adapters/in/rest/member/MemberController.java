package com.mrp4sten.shapeup.framework.adapters.in.rest.member;

import com.mrp4sten.shapeup.application.ports.in.MemberUseCase;
import com.mrp4sten.shapeup.framework.adapters.in.rest.RequestBodies;
import com.mrp4sten.shapeup.framework.adapters.in.rest.api.MembersApi;
import com.mrp4sten.shapeup.framework.adapters.in.rest.mapper.MemberRestMapper;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.AddMemberRequest;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.ChangeRoleRequest;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class MemberController implements MembersApi {

    private final MemberUseCase members;

    @Override
    public Response listMembers(Integer id) {
        return Response.ok(members.list(id).stream().map(MemberRestMapper::toResponse).toList()).build();
    }

    @Override
    public Response addMember(Integer id, AddMemberRequest request) {
        RequestBodies.require(request);
        var added = members.add(id, request.getEmail(), MemberRestMapper.toDomain(request.getRole()));
        return Response.status(Response.Status.CREATED).entity(MemberRestMapper.toResponse(added)).build();
    }

    @Override
    public Response changeMemberRole(Integer id, String userId, ChangeRoleRequest request) {
        RequestBodies.require(request);
        var changed = members.changeRole(id, userId, MemberRestMapper.toDomain(request.getRole()));
        return Response.ok(MemberRestMapper.toResponse(changed)).build();
    }

    @Override
    public Response removeMember(Integer id, String userId) {
        members.remove(id, userId);
        return Response.noContent().build();
    }
}
