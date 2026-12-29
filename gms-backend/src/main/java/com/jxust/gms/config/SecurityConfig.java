package com.jxust.gms.config;

import com.jxust.gms.security.JwtAccessDeniedHandler;
import com.jxust.gms.security.JwtAuthenticationEntryPoint;
import com.jxust.gms.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/login", "/error").permitAll()
                        // 用户管理仅管理员
                        .requestMatchers("/api/v1/users/**").hasRole("ADMIN")
                        // 成绩审核仅管理员
                        .requestMatchers("/api/v1/grades/review/**").hasRole("ADMIN")
                        // 成绩单：查询允许教师和管理员，保存/提交/导入仅任课教师
                        .requestMatchers(HttpMethod.GET, "/api/v1/grades/sheet/**").hasAnyRole("TEACHER", "ADMIN")
                        .requestMatchers("/api/v1/grades/sheet/**").hasRole("TEACHER")
                        // 学生查询本人成绩
                        .requestMatchers("/api/v1/grades/my/**").hasRole("STUDENT")
                        // 选课仅学生
                        .requestMatchers("/api/v1/enrollments/**").hasRole("STUDENT")
                        // 调课审核管理接口仅管理员，教师申请与查询登录即可
                        .requestMatchers("/api/v1/schedule-changes/admin/**").hasRole("ADMIN")
                        // 考试安排：我的考试查询登录即可，排考管理仅管理员
                        .requestMatchers(HttpMethod.GET, "/api/v1/exams/my").authenticated()
                        .requestMatchers("/api/v1/exams/**").hasRole("ADMIN")
                        // 通知：发布与删除仅管理员，查看/已读登录即可
                        .requestMatchers(HttpMethod.POST, "/api/v1/notices/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/notices/**").hasRole("ADMIN")
                        // 统计：概览与学期分析仅管理员，成绩指标与排名允许教师
                        .requestMatchers("/api/v1/stats/overview", "/api/v1/stats/semester/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/stats/teaching-class/**", "/api/v1/stats/class/**")
                        .hasAnyRole("ADMIN", "TEACHER")
                        // 学生管理：查询允许教师，增删改与导入仅管理员
                        .requestMatchers(HttpMethod.GET, "/api/v1/students/**").hasAnyRole("ADMIN", "TEACHER")
                        // 基础数据：查询登录即可，增删改仅管理员
                        .requestMatchers(HttpMethod.POST, "/api/v1/colleges/**", "/api/v1/majors/**",
                                "/api/v1/classes/**", "/api/v1/students/**", "/api/v1/teachers/**",
                                "/api/v1/semesters/**", "/api/v1/courses/**", "/api/v1/teaching-classes/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/colleges/**", "/api/v1/majors/**",
                                "/api/v1/classes/**", "/api/v1/students/**", "/api/v1/teachers/**",
                                "/api/v1/semesters/**", "/api/v1/courses/**", "/api/v1/teaching-classes/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/colleges/**", "/api/v1/majors/**",
                                "/api/v1/classes/**", "/api/v1/students/**", "/api/v1/teachers/**",
                                "/api/v1/semesters/**", "/api/v1/courses/**", "/api/v1/teaching-classes/**")
                        .hasRole("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
