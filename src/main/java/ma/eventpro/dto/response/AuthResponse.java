package ma.eventpro.dto.response;

import java.util.Collection;

public record AuthResponse(String userName , Collection<String> authorities) {
}
