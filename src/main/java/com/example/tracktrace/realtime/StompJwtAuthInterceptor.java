package com.example.tracktrace.realtime;

import com.example.tracktrace.security.AuthUserService;
import com.example.tracktrace.security.JwtService;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StompJwtAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final AuthUserService authUserService;

    public StompJwtAuthInterceptor(JwtService jwtService, AuthUserService authUserService) {
        this.jwtService = jwtService;
        this.authUserService = authUserService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String auth = accessor.getFirstNativeHeader("Authorization");
            if (auth == null || !auth.startsWith("Bearer ")) {
                throw new IllegalArgumentException("Missing Authorization header for WebSocket CONNECT");
            }

            String token = auth.substring(7);
            String username = jwtService.extractUsername(token);
            var user = authUserService.loadByUsername(username);

            if (!jwtService.isTokenValid(token, username)) {
                throw new IllegalArgumentException("Invalid token");
            }

            var authentication = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.role()))
            );
            accessor.setUser(authentication);
        }

        return message;
    }
}