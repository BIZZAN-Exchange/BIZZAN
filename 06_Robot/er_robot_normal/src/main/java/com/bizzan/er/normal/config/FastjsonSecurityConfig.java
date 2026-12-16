package com.bizzan.er.normal.config;

import com.alibaba.fastjson.parser.ParserConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * Fastjson安全配置
 * 禁用autoType功能,防止反序列化漏洞攻击
 */
@Configuration
public class FastjsonSecurityConfig {
    private static final Logger logger = LoggerFactory.getLogger(FastjsonSecurityConfig.class);
    
    @PostConstruct
    public void configureFastjson() {
        // 全局禁用autoType支持(防止反序列化漏洞)
        ParserConfig.getGlobalInstance().setAutoTypeSupport(false);
        
        logger.info("✅ Fastjson安全配置已加载 - autoType已禁用");
        logger.warn("⚠️ 如果业务需要使用autoType,请谨慎评估安全风险并配置白名单");
    }
}
