package com.mrp4sten.shapeup.application.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.ProjectMemberRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.TaskRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UserRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.AccessDeniedException;
import com.mrp4sten.shapeup.domain.exception.ConflictException;
import com.mrp4sten.shapeup.domain.exception.MemberNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UserNotFoundException;
import com.mrp4sten.shapeup.domain.model.ProjectMember;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import com.mrp4sten.shapeup.domain.model.User;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MemberServiceTest {

    private static final User BOB = new User("bob", "bob@example.com", "Bob");

    private final ProjectMemberRepositoryPort members = mock(ProjectMemberRepositoryPort.class);
    private final UserRepositoryPort users = mock(UserRepositoryPort.class);
    private final CurrentUserPort currentUser = mock(CurrentUserPort.class);
    private final TaskRepositoryPort tasks = mock(TaskRepositoryPort.class);
    private final MemberService service = new MemberService(
            members, users, new ProjectAccess(members, mock(UseCaseRepositoryPort.class), currentUser), currentUser, tasks);

    MemberServiceTest() {
        when(currentUser.id()).thenReturn("alice");
        when(users.findByEmail("bob@example.com")).thenReturn(Optional.of(BOB));
        when(users.findById("bob")).thenReturn(Optional.of(BOB));
    }

    private void role(String userId, ProjectRole role) {
        when(members.findRole(1, userId)).thenReturn(Optional.of(role));
    }

    @Test
    void ownersAddMembersByEmailIgnoringCase() {
        role("alice", ProjectRole.OWNER);

        ProjectMember added = service.add(1, "  Bob@Example.com ", ProjectRole.EDITOR);

        assertEquals(new ProjectMember(1, BOB, ProjectRole.EDITOR), added);
        verify(members).save(1, "bob", ProjectRole.EDITOR);
    }

    @Test
    void editorsCannotAddMembers() {
        role("alice", ProjectRole.EDITOR);

        assertThrows(AccessDeniedException.class, () -> service.add(1, "bob@example.com", ProjectRole.VIEWER));
        verify(members, never()).save(any(), anyString(), any());
    }

    @Test
    void addingSomeoneWhoNeverSignedInFails() {
        role("alice", ProjectRole.OWNER);

        assertThrows(UserNotFoundException.class, () -> service.add(1, "ghost@example.com", ProjectRole.VIEWER));
    }

    @Test
    void addingAnExistingMemberIsAConflict() {
        role("alice", ProjectRole.OWNER);
        role("bob", ProjectRole.VIEWER);

        assertThrows(ConflictException.class, () -> service.add(1, "bob@example.com", ProjectRole.EDITOR));
    }

    @Test
    void theLastOwnerCannotStepDownOrLeave() {
        role("alice", ProjectRole.OWNER);
        when(members.countWithRole(1, ProjectRole.OWNER)).thenReturn(1L);

        assertThrows(ConflictException.class, () -> service.changeRole(1, "alice", ProjectRole.EDITOR));
        assertThrows(ConflictException.class, () -> service.remove(1, "alice"));
        verify(members, never()).delete(any(), anyString());
    }

    @Test
    void anOwnerCanStepDownOnceThereIsAnotherOwner() {
        role("alice", ProjectRole.OWNER);
        when(users.findById("alice")).thenReturn(Optional.of(new User("alice", null, "Alice")));
        when(members.countWithRole(1, ProjectRole.OWNER)).thenReturn(2L);

        service.changeRole(1, "alice", ProjectRole.EDITOR);

        verify(members).save(1, "alice", ProjectRole.EDITOR);
    }

    @Test
    void anyMemberCanLeaveButOnlyOwnersRemoveOthers() {
        role("alice", ProjectRole.VIEWER);
        role("bob", ProjectRole.EDITOR);

        assertThrows(AccessDeniedException.class, () -> service.remove(1, "bob"));
        service.remove(1, "alice");

        verify(members).delete(1, "alice");
        verify(tasks).unassignInProject(1, "alice");
        verify(members, never()).delete(1, "bob");
    }

    @Test
    void changingTheRoleOfANonMemberFails() {
        role("alice", ProjectRole.OWNER);

        assertThrows(MemberNotFoundException.class, () -> service.changeRole(1, "carol", ProjectRole.VIEWER));
    }
}
