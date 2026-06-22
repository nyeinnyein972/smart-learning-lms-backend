package com.hmi.s_lms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Frontend ကနေ WebSocket လာချိတ်ရမယ့်(Handshake Endpoint)
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("http://localhost:[*]", "http://127.0.0.1:[*]")
                .withSockJS(); // Browser အဟောင်းတွေမှာပါ အလုပ်လုပ်အောင် SockJS ထည့်ပေးတယ်
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Backend ကနေ ကျောင်းသားတွေဆီ Message ပြန်ပစ်ပေးမယ့် ရှေ့ကခံမယ့် Prefix
        registry.enableSimpleBroker("/topic", "/user");
        
        // Frontend ကနေ Backend ဆီ Message လှမ်းပို့ချင်ရင် သုံးမယ့် Prefix
        registry.setApplicationDestinationPrefixes("/app");
        
        // သီးသန့် User တစ်ယောက်ချင်းစီဆီ ပို့မယ့် Prefix
        registry.setUserDestinationPrefix("/user");
    }
}