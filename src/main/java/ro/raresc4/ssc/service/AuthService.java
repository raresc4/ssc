package ro.raresc4.ssc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ro.raresc4.ssc.dto.AuthResponseDto;
import ro.raresc4.ssc.dto.RefreshRequestDto;
import ro.raresc4.ssc.dto.UserDto;
import ro.raresc4.ssc.exception.ConflictException;
import ro.raresc4.ssc.exception.NotFoundException;
import ro.raresc4.ssc.mapper.UserMapper;
import ro.raresc4.ssc.model.Token;
import ro.raresc4.ssc.model.User;
import ro.raresc4.ssc.repository.TokenRepository;
import ro.raresc4.ssc.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    public AuthResponseDto register(UserDto request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new ConflictException("Username already exists");
        }
        var user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();
        var savedUser = userRepository.save(user);
        var jwtToken = jwtService.generateToken(user.getUsername());
        var refreshToken = jwtService.generateRefreshToken(user.getUsername());
        saveUserToken(savedUser, jwtToken, refreshToken);
        return AuthResponseDto.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getJwtExpiration())
                .user(userMapper.toDto(savedUser))
                .build();
    }

    public AuthResponseDto login(UserDto request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new NotFoundException("User not found"));
        return getAuthResponseDto(user);
    }

    public AuthResponseDto refresh(RefreshRequestDto request) {
        String refreshToken = request.getRefreshToken();
        String username = jwtService.extractUsername(refreshToken);
        if (username != null) {
            var user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new NotFoundException("User not found"));
            var token = tokenRepository.findByRefreshToken(refreshToken)
                    .orElseThrow(() -> new NotFoundException("Refresh token not found"));

            if (jwtService.isTokenValid(refreshToken, user.getUsername()) && !token.isRevoked() && !token.isExpired()) {
                return getAuthResponseDto(user);
            }
        }
        throw new NotFoundException("Invalid refresh token");
    }

    private AuthResponseDto getAuthResponseDto(User user) {
        var newAccessToken = jwtService.generateToken(user.getUsername());
        var newRefreshToken = jwtService.generateRefreshToken(user.getUsername());
        revokeAllUserTokens(user);
        saveUserToken(user, newAccessToken, newRefreshToken);
        return AuthResponseDto.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtService.getJwtExpiration())
                .user(userMapper.toDto(user))
                .build();
    }

    private void saveUserToken(User user, String accessToken, String refreshToken) {
        var token = Token.builder()
                .user(user)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(User user) {
        var validUserTokens = tokenRepository.findAllValidTokensByUser(user.getId());
        if (validUserTokens.isEmpty()) {
            return;
        }
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }
}
