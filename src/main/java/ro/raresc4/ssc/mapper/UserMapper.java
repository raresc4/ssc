package ro.raresc4.ssc.mapper;

import org.springframework.stereotype.Component;
import ro.raresc4.ssc.dto.UserDto;
import ro.raresc4.ssc.model.User;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
