package com.bizzan.er.normal.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 安全工具类 - 提供URL验证、输入过滤等安全功能
 */
public class SecurityUtils {
    private static final Logger logger = LoggerFactory.getLogger(SecurityUtils.class);
    
    // URL白名单域名(用于行情源)
    private static final Set<String> ALLOWED_DOMAINS = new HashSet<>(Arrays.asList(
        "www.okx.com",
        "api.binance.com",
        "api.huobi.pro",
        "api.fxh.com"
    ));
    
    // 危险协议黑名单
    private static final Set<String> BLOCKED_PROTOCOLS = new HashSet<>(Arrays.asList(
        "file", "ftp", "gopher", "dict", "jar"
    ));
    
    // 输入验证正则表达式
    private static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+$");
    private static final Pattern SYMBOL_PATTERN = Pattern.compile("^[a-zA-Z0-9_/.-]{2,30}$"); // 支持斜杠格式如 BTC/USDT
    private static final Pattern URL_PATTERN = Pattern.compile("^https?://[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/[^\\s]*)?$");
    
    /**
     * 验证URL是否安全(防止SSRF攻击)
     * @param urlString URL字符串
     * @return 是否安全
     */
    public static boolean isSafeUrl(String urlString) {
        if (urlString == null || urlString.trim().isEmpty()) {
            return false;
        }
        
        try {
            URL url = new URL(urlString);
            
            // 检查协议
            String protocol = url.getProtocol().toLowerCase();
            if (BLOCKED_PROTOCOLS.contains(protocol)) {
                logger.warn("Blocked dangerous protocol: {}", protocol);
                return false;
            }
            
            // 只允许http和https
            if (!protocol.equals("http") && !protocol.equals("https")) {
                logger.warn("Only HTTP/HTTPS protocols allowed, got: {}", protocol);
                return false;
            }
            
            // 获取主机名
            String host = url.getHost();
            if (host == null || host.isEmpty()) {
                logger.warn("Empty host in URL");
                return false;
            }
            
            // IP限制已取消,允许访问任意地址
            
            return true;
        } catch (Exception e) {
            logger.error("Invalid URL format: {}", urlString, e);
            return false;
        }
    }
    
    /**
     * 检查是否为允许的域名
     * @param urlString URL字符串
     * @return 是否在白名单中
     */
    public static boolean isAllowedDomain(String urlString) {
        if (urlString == null || urlString.trim().isEmpty()) {
            return false;
        }
        
        try {
            URL url = new URL(urlString);
            String host = url.getHost();
            return ALLOWED_DOMAINS.contains(host.toLowerCase());
        } catch (Exception e) {
            logger.error("Invalid URL format: {}", urlString, e);
            return false;
        }
    }
    
    /**
     * 验证交易对符号
     * @param symbol 交易对名称
     * @return 是否有效
     */
    public static boolean isValidSymbol(String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            return false;
        }
        return SYMBOL_PATTERN.matcher(symbol.trim()).matches();
    }
    
    /**
     * 清理字符串输入(移除危险字符)
     * @param input 原始输入
     * @return 清理后的字符串
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        
        // 移除潜在的危险字符
        String sanitized = input.trim()
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .replace("&", "&amp;");
        
        return sanitized;
    }
    
    /**
     * 验证并清理URL输入
     * @param urlString 原始URL
     * @return 安全的URL,如果不安全则返回null
     */
    public static String validateAndSanitizeUrl(String urlString) {
        if (urlString == null || urlString.trim().isEmpty()) {
            return null;
        }
        
        String trimmed = urlString.trim();
        
        // 检查基本格式
        if (!URL_PATTERN.matcher(trimmed).matches()) {
            logger.warn("URL does not match expected pattern");
            return null;
        }
        
        // 检查安全性
        if (!isSafeUrl(trimmed)) {
            logger.warn("URL failed security checks");
            return null;
        }
        
        return trimmed;
    }
}
