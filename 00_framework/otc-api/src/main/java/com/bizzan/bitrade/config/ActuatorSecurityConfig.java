package com.bizzan.bitrade.config;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

@Configuration
@EnableWebSecurity
public class ActuatorSecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    Environment env;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        String contextPath = env.getProperty("management.context-path");
        if (StringUtils.isEmpty(contextPath)) {
            contextPath = "";
        }


        // 限制访问权限：仅允许管理员访问actuator端点
        http.authorizeRequests().antMatchers("/**" + contextPath + "/**").hasRole("ADMIN").anyRequest().permitAll().and().httpBasic();
    }
}