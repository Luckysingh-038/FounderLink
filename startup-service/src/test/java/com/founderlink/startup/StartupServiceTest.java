package com.founderlink.startup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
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

import com.founderlink.startup.dto.StartupRequest;
import com.founderlink.startup.dto.StartupResponse;
import com.founderlink.startup.entity.Startup;
import com.founderlink.startup.event.EventPublisher;
import com.founderlink.startup.exception.ResourceNotFoundException;
import com.founderlink.startup.repository.StartupRepository;
import com.founderlink.startup.service.StartupService;

@ExtendWith(MockitoExtension.class)
public class StartupServiceTest {

    @Mock
    private StartupRepository startupRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private StartupService startupService;

    private StartupRequest request;
    private Startup startup;

    @BeforeEach
    public void setUp() {

        // Setup request
        request = new StartupRequest();
        request.setName("EduTech AI");
        request.setDescription("AI powered learning");
        request.setIndustry("EdTech");
        request.setProblemStatement("Students lack guidance");
        request.setSolution("AI tutoring");
        request.setFundingGoal(500000.0);
        request.setStage("MVP");
        request.setFounderId(1L);

        // Setup startup entity
        startup = new Startup();
        startup.setId(1L);
        startup.setName("EduTech AI");
        startup.setDescription("AI powered learning");
        startup.setIndustry("EdTech");
        startup.setProblemStatement("Students lack guidance");
        startup.setSolution("AI tutoring");
        startup.setFundingGoal(500000.0);
        startup.setStage("MVP");
        startup.setFounderId(1L);
    }

    // ─── CREATE STARTUP TESTS ───

    @Test
    public void testCreateStartup_Success() {
        when(startupRepository.save(any(Startup.class)))
            .thenReturn(startup);

        StartupResponse response =
            startupService.createStartup(request);

        assertNotNull(response);
        assertEquals("EduTech AI", response.getName());
        assertEquals("EdTech", response.getIndustry());
        assertEquals("MVP", response.getStage());
        verify(startupRepository, times(1))
            .save(any(Startup.class));
    }

    @Test
    public void testCreateStartup_EmptyName() {
        request.setName("");

        assertThrows(RuntimeException.class, () -> {
            startupService.createStartup(request);
        });
    }

    @Test
    public void testCreateStartup_InvalidFundingGoal() {
        request.setFundingGoal(-100.0);

        assertThrows(RuntimeException.class, () -> {
            startupService.createStartup(request);
        });
    }

    @Test
    public void testCreateStartup_EmptyStage() {
        request.setStage("");

        assertThrows(RuntimeException.class, () -> {
            startupService.createStartup(request);
        });
    }

    // ─── GET STARTUP TESTS ───

    @Test
    public void testGetStartupById_Success() {
        when(startupRepository.findById(anyLong()))
            .thenReturn(Optional.of(startup));

        StartupResponse response =
            startupService.getStartupById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("EduTech AI", response.getName());
    }

    @Test
    public void testGetStartupById_NotFound() {
        when(startupRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            startupService.getStartupById(999L);
        });
    }

    // ─── GET ALL STARTUPS TESTS ───

    @Test
    public void testGetAllStartups_Success() {
        when(startupRepository.findAll())
            .thenReturn(Arrays.asList(startup));

        List<StartupResponse> responses =
            startupService.getAllStartups();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("EduTech AI", responses.get(0).getName());
    }

    @Test
    public void testGetAllStartups_EmptyList() {
        when(startupRepository.findAll())
            .thenReturn(Arrays.asList());

        List<StartupResponse> responses =
            startupService.getAllStartups();

        assertNotNull(responses);
        assertEquals(0, responses.size());
    }

    // ─── UPDATE STARTUP TESTS ───

    @Test
    public void testUpdateStartup_Success() {
        request.setName("EduTech AI Updated");

        Startup updatedStartup = new Startup();
        updatedStartup.setId(1L);
        updatedStartup.setName("EduTech AI Updated");
        updatedStartup.setDescription("AI powered learning");
        updatedStartup.setIndustry("EdTech");
        updatedStartup.setProblemStatement("Students lack guidance");
        updatedStartup.setSolution("AI tutoring");
        updatedStartup.setFundingGoal(500000.0);
        updatedStartup.setStage("MVP");
        updatedStartup.setFounderId(1L);

        when(startupRepository.findById(anyLong()))
            .thenReturn(Optional.of(startup));
        when(startupRepository.save(any(Startup.class)))
            .thenReturn(updatedStartup);

        StartupResponse response =
            startupService.updateStartup(1L, request);

        assertNotNull(response);
        assertEquals("EduTech AI Updated", response.getName());
        verify(startupRepository, times(1))
            .save(any(Startup.class));
    }

    @Test
    public void testUpdateStartup_NotFound() {
        when(startupRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            startupService.updateStartup(999L, request);
        });
    }

    // ─── DELETE STARTUP TESTS ───

    @Test
    public void testDeleteStartup_Success() {
        when(startupRepository.findById(anyLong()))
            .thenReturn(Optional.of(startup));

        String result = startupService.deleteStartup(1L);

        assertEquals("Startup deleted successfully!", result);
        verify(startupRepository, times(1)).deleteById(1L);
    }

    @Test
    public void testDeleteStartup_NotFound() {
        when(startupRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            startupService.deleteStartup(999L);
        });
    }

    // ─── SEARCH TESTS ───

    @Test
    public void testGetByIndustry_Success() {
        when(startupRepository.findByIndustry(anyString()))
            .thenReturn(Arrays.asList(startup));

        List<StartupResponse> responses =
            startupService.getByIndustry("EdTech");

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("EdTech", responses.get(0).getIndustry());
    }

    @Test
    public void testGetByStage_Success() {
        when(startupRepository.findByStage(anyString()))
            .thenReturn(Arrays.asList(startup));

        List<StartupResponse> responses =
            startupService.getByStage("MVP");

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("MVP", responses.get(0).getStage());
    }
}