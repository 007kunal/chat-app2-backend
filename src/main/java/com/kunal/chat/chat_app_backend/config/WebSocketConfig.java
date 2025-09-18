package com.kunal.chat.chat_app_backend.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer
{

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        // /topic/messages ko subscribe krta h server is route par message bhej skta h

        config.setApplicationDestinationPrefixes("/app");
        //un messages ke lie set krta h jo server side ho hanle karni hoti h
        // /app/chat
        //server-side:@MessagingMapping("/chat")

    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/chat")//ispe connection establish hoga
                .setAllowedOrigins(AppConstants.FRONT_END_BASE_URL)//this will chnage in frontend
                .withSockJS();//enables websocket fallback
    }
    // chat endpoint par connection establish hoga
}
