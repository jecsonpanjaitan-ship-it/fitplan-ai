package com.fitplan.config;

import com.fitplan.service.UserService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final UserService userService;

    public WebConfig(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new OnboardingInterceptor(userService))
                .addPathPatterns("/dashboard", "/plan", "/plan/**", "/progress", "/meals", "/meals/**", "/shopping", "/shopping/**", "/profile", "/profile/**", "/assistant", "/assistant/**");
    }
}
