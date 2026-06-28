package com.medicare.backend.service;

import com.medicare.backend.dto.UserProfileDto;
import com.medicare.backend.entity.UserProfile;
import com.medicare.backend.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {

    @Autowired
    private UserProfileRepository profileRepository;

    @Transactional
    public void createProfile(UserProfileDto dto) {
        if (profileRepository.findByUserId(dto.getUserId()).isPresent()) {
            throw new RuntimeException("Profile already exists for user ID: " + dto.getUserId());
        }

        UserProfile profile = UserProfile.builder()
                .userId(dto.getUserId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .gender(dto.getGender())
                .dateOfBirth(dto.getDateOfBirth())
                .build();

        profileRepository.save(profile);
    }

    public UserProfileDto getProfileByUserId(Long userId) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for user ID: " + userId));

        return UserProfileDto.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .phone(profile.getPhone())
                .address(profile.getAddress())
                .gender(profile.getGender())
                .dateOfBirth(profile.getDateOfBirth())
                .build();
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, UserProfileDto dto) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for user ID: " + userId));

        profile.setFirstName(dto.getFirstName());
        profile.setLastName(dto.getLastName());
        profile.setPhone(dto.getPhone());
        profile.setAddress(dto.getAddress());
        profile.setGender(dto.getGender());
        profile.setDateOfBirth(dto.getDateOfBirth());

        profile = profileRepository.save(profile);

        return UserProfileDto.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .phone(profile.getPhone())
                .address(profile.getAddress())
                .gender(profile.getGender())
                .dateOfBirth(profile.getDateOfBirth())
                .build();
    }
}
