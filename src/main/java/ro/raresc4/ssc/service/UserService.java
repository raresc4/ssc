package ro.raresc4.ssc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ro.raresc4.ssc.dto.UserDto;
import ro.raresc4.ssc.exception.NotFoundException;
import ro.raresc4.ssc.mapper.UserMapper;
import ro.raresc4.ssc.model.User;
import ro.raresc4.ssc.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserDto getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return userMapper.toDto(user);
    }
}
