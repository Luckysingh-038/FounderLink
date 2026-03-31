package com.founderlink.user;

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

import com.founderlink.user.dto.UserProfileRequest;
import com.founderlink.user.dto.UserProfileResponse;
import com.founderlink.user.entity.UserProfile;
import com.founderlink.user.exception.DuplicateResourceException;
import com.founderlink.user.exception.ResourceNotFoundException;
import com.founderlink.user.repository.UserProfileRepository;
import com.founderlink.user.service.UserProfileService;

@ExtendWith(MockitoExtension.class)
public class UserProfileServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileService userProfileService;

    private UserProfileRequest request;
    private UserProfile userProfile;

    @BeforeEach
    public void setUp() {

        // Setup request
        request = new UserProfileRequest();
        request.setUserId(1L);
        request.setName("John Founder");
        request.setEmail("john@example.com");
        request.setBio("Passionate entrepreneur");
        request.setSkills("Java, Spring Boot");
        request.setExperience("5 years");
        request.setPortfolioLink("https://github.com/john");
        request.setRole("ROLE_FOUNDER");

        // Setup user profile
        userProfile = new UserProfile();
        userProfile.setId(1L);
        userProfile.setUserId(1L);
        userProfile.setName("John Founder");
        userProfile.setEmail("john@example.com");
        userProfile.setBio("Passionate entrepreneur");
        userProfile.setSkills("Java, Spring Boot");
        userProfile.setExperience("5 years");
        userProfile.setPortfolioLink("https://github.com/john");
        userProfile.setRole("ROLE_FOUNDER");
    }

    // ─── CREATE PROFILE TESTS ───

    @Test
    public void testCreateProfile_Success() {
        when(userProfileRepository.findByEmail(anyString()))
            .thenReturn(Optional.empty());
        when(userProfileRepository.save(any(UserProfile.class)))
            .thenReturn(userProfile);

        UserProfileResponse response =
            userProfileService.createProfile(request);

        assertNotNull(response);
        assertEquals("John Founder", response.getName());
        assertEquals("john@example.com", response.getEmail());
        verify(userProfileRepository, times(1))
            .save(any(UserProfile.class));
    }

    @Test
    public void testCreateProfile_DuplicateEmail() {
        when(userProfileRepository.findByEmail(anyString()))
            .thenReturn(Optional.of(userProfile));

        assertThrows(DuplicateResourceException.class, () -> {
            userProfileService.createProfile(request);
        });
    }

    @Test
    public void testCreateProfile_EmptyName() {
        request.setName("");

        assertThrows(RuntimeException.class, () -> {
            userProfileService.createProfile(request);
        });
    }

    @Test
    public void testCreateProfile_EmptyEmail() {
        request.setEmail("");

        assertThrows(RuntimeException.class, () -> {
            userProfileService.createProfile(request);
        });
    }

    // ─── GET PROFILE TESTS ───

    @Test
    public void testGetProfileById_Success() {
        when(userProfileRepository.findById(anyLong()))
            .thenReturn(Optional.of(userProfile));

        UserProfileResponse response =
            userProfileService.getProfileById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Founder", response.getName());
    }

    @Test
    public void testGetProfileById_NotFound() {
        when(userProfileRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userProfileService.getProfileById(999L);
        });
    }

    // ─── GET ALL PROFILES TESTS ───

    @Test
    public void testGetAllProfiles_Success() {
        when(userProfileRepository.findAll())
            .thenReturn(Arrays.asList(userProfile));

        List<UserProfileResponse> responses =
            userProfileService.getAllProfiles();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("John Founder", responses.get(0).getName());
    }

    @Test
    public void testGetAllProfiles_EmptyList() {
        when(userProfileRepository.findAll())
            .thenReturn(Arrays.asList());

        List<UserProfileResponse> responses =
            userProfileService.getAllProfiles();

        assertNotNull(responses);
        assertEquals(0, responses.size());
    }

    // ─── UPDATE PROFILE TESTS ───

    @Test
    public void testUpdateProfile_Success() {
        request.setName("John Updated");
        request.setBio("Updated bio");

        UserProfile updatedProfile = new UserProfile();
        updatedProfile.setId(1L);
        updatedProfile.setName("John Updated");
        updatedProfile.setEmail("john@example.com");
        updatedProfile.setBio("Updated bio");
        updatedProfile.setSkills("Java, Spring Boot");
        updatedProfile.setExperience("5 years");
        updatedProfile.setPortfolioLink("https://github.com/john");
        updatedProfile.setRole("ROLE_FOUNDER");

        when(userProfileRepository.findById(anyLong()))
            .thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class)))
            .thenReturn(updatedProfile);

        UserProfileResponse response =
            userProfileService.updateProfile(1L, request);

        assertNotNull(response);
        assertEquals("John Updated", response.getName());
        verify(userProfileRepository, times(1))
            .save(any(UserProfile.class));
    }

    @Test
    public void testUpdateProfile_NotFound() {
        when(userProfileRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userProfileService.updateProfile(999L, request);
        });
    }
}