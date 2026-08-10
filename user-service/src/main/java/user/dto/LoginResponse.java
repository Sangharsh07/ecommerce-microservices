package user.dto;

import lombok.Builder;
import lombok.Data;

@Data	
@Builder
public class LoginResponse {
    private String token;           // The JWT
    private String tokenType;       // Always "Bearer"
    private Long expiresInMs;       // Token validity in milliseconds
    private UserResponse user;      // User profile data
}
