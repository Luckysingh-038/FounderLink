package com.founderlink.team;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.founderlink.team.dto.TeamRequest;
import com.founderlink.team.dto.TeamResponse;
import com.founderlink.team.entity.TeamMember;
import com.founderlink.team.event.EventPublisher;
import com.founderlink.team.exception.InvalidInputException;
import com.founderlink.team.exception.ResourceNotFoundException;
import com.founderlink.team.repository.TeamRepository;
import com.founderlink.team.service.TeamService;

@ExtendWith(MockitoExtension.class)
public class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private TeamService teamService;

    private TeamRequest request;
    private TeamMember teamMember;

    @BeforeEach
    public void setUp() {

        // Setup request
        request = new TeamRequest();
        request.setStartupId(1L);
        request.setUserId(2L);
        request.setRole("CTO");

        // Setup team member
        teamMember = new TeamMember();
        teamMember.setId(1L);
        teamMember.setStartupId(1L);
        teamMember.setUserId(2L);
        teamMember.setRole("CTO");
        teamMember.setStatus("PENDING");
    }

    // ─── INVITE MEMBER TESTS ───

    @Test
    public void testInviteMember_Success() {
        when(teamRepository.save(any(TeamMember.class)))
            .thenReturn(teamMember);

        TeamResponse response = teamService.inviteMember(request);

        assertNotNull(response);
        assertEquals(1L, response.getStartupId());
        assertEquals(2L, response.getUserId());
        assertEquals("CTO", response.getRole());
        assertEquals("PENDING", response.getStatus());
        verify(teamRepository, times(1))
            .save(any(TeamMember.class));
    }

    @Test
    public void testInviteMember_NullStartupId() {
        request.setStartupId(null);

        assertThrows(InvalidInputException.class, () -> {
            teamService.inviteMember(request);
        });
    }

    @Test
    public void testInviteMember_NullUserId() {
        request.setUserId(null);

        assertThrows(InvalidInputException.class, () -> {
            teamService.inviteMember(request);
        });
    }

    @Test
    public void testInviteMember_EmptyRole() {
        request.setRole("");

        assertThrows(InvalidInputException.class, () -> {
            teamService.inviteMember(request);
        });
    }

    // ─── ACCEPT INVITATION TESTS ───

    @Test
    public void testAcceptInvitation_Success() {
        TeamMember acceptedMember = new TeamMember();
        acceptedMember.setId(1L);
        acceptedMember.setStartupId(1L);
        acceptedMember.setUserId(2L);
        acceptedMember.setRole("CTO");
        acceptedMember.setStatus("ACCEPTED");

        when(teamRepository.findById(anyLong()))
            .thenReturn(Optional.of(teamMember));
        when(teamRepository.save(any(TeamMember.class)))
            .thenReturn(acceptedMember);

        TeamResponse response = teamService.acceptInvitation(1L);

        assertNotNull(response);
        assertEquals("ACCEPTED", response.getStatus());
        verify(teamRepository, times(1))
            .save(any(TeamMember.class));
    }

    @Test
    public void testAcceptInvitation_NotFound() {
        when(teamRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            teamService.acceptInvitation(999L);
        });
    }

    // ─── GET TEAM TESTS ───

    @Test
    public void testGetTeamByStartup_Success() {
        when(teamRepository.findByStartupId(anyLong()))
            .thenReturn(Arrays.asList(teamMember));

        List<TeamResponse> responses =
            teamService.getTeamByStartup(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getStartupId());
    }

    @Test
    public void testGetTeamByStartup_EmptyList() {
        when(teamRepository.findByStartupId(anyLong()))
            .thenReturn(Arrays.asList());

        List<TeamResponse> responses =
            teamService.getTeamByStartup(999L);

        assertNotNull(responses);
        assertEquals(0, responses.size());
    }

    @Test
    public void testGetTeamByUser_Success() {
        when(teamRepository.findByUserId(anyLong()))
            .thenReturn(Arrays.asList(teamMember));

        List<TeamResponse> responses =
            teamService.getTeamByUser(2L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(2L, responses.get(0).getUserId());
    }

    @Test
    public void testGetAllMembers_Success() {
        when(teamRepository.findAll())
            .thenReturn(Arrays.asList(teamMember));

        List<TeamResponse> responses =
            teamService.getAllMembers();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("CTO", responses.get(0).getRole());
    }
}