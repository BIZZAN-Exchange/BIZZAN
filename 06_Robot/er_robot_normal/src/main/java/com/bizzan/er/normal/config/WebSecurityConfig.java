package com.bizzan.er.normal.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

/**
 * Web安全配置
 * 配置CORS跨域限制
 */
@Configuration
public class WebSecurityConfig extends WebMvcConfigurerAdapter {
    
    private static final Logger logger = LoggerFactory.getLogger(WebSecurityConfig.class);
    
    /**
     * 配置CORS跨域策略
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 严格限制允许的域名
        registry.addMapping("/api/**")
            .allowedOrigins(
                "https://admin.bizzan.biz",      // 管理后台
                "https://www.bizzan.biz"          // 主站
            )
            .allowedMethods("GET", "POST")        // 仅允许GET和POST
            .allowedHeaders("*")
            .allowCredentials(true)               // 允许携带凭证
            .maxAge(3600);                        // 预检请求缓存1小时
        
        logger.info("CORS配置已加载 - 仅允许受信任域名访问");
    }
}
