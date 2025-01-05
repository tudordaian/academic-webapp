//package com.example.moodle.configuration;
//
//import com.example.moodle.grpc.IdmServiceClient;
//import com.example.moodle.grpc.JwtInterceptor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Lazy;
//import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//@Configuration
//public class WebConfig implements WebMvcConfigurer {
//
//    private final JwtInterceptor jwtInterceptor;
//
//    public WebConfig(@Lazy JwtInterceptor jwtInterceptor) {
//        this.jwtInterceptor = jwtInterceptor;
//    }
//
//    @Bean
//    public IdmServiceClient idmServiceClient() {
//        return new IdmServiceClient("localhost", 50051);
//    }
//
//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(jwtInterceptor).addPathPatterns("/**");
//    }
//
//}
