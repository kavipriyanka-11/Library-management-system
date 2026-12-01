package com.kavipriyanka.library.service;

import com.kavipriyanka.library.dto.MemberResponse;
import com.kavipriyanka.library.dto.PageResponse;
import com.kavipriyanka.library.entity.Role;
import com.kavipriyanka.library.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

    private final UserRepository userRepository;

    public MemberService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<MemberResponse> getMembers(int page, int size) {
        return PageResponse.from(
                userRepository.findByRole(Role.MEMBER, PageRequest.of(page, size, Sort.by("name").ascending())),
                MemberResponse::from);
    }
}
