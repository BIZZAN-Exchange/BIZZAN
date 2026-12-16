/**
 * 前端安全配置
 * 提供XSS防护、输入验证等功能
 */

// XSS危险字符映射表
const XSS_MAP = {
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#x27;',
    '/': '&#x2F;',
    '=': '&#x3D;',
    '`': '&#x60;'
};

/**
 * XSS转义函数
 * @param {string} str - 需要转义的字符串
 * @returns {string} 转义后的字符串
 */
export const escapeHtml = (str) => {
    if (typeof str !== 'string') return str;
    return str.replace(/[&<>"'\/=`]/g, (char) => XSS_MAP[char] || char);
};

/**
 * 去除HTML标签
 * @param {string} html - HTML字符串
 * @returns {string} 纯文本
 */
export const stripHtml = (html) => {
    if (typeof html !== 'string') return '';
    return html.replace(/<[^>]*>/g, '');
};

/**
 * 验证URL格式（防止javascript:协议攻击）
 * @param {string} url - URL地址
 * @returns {boolean} 是否合法
 */
export const isValidUrl = (url) => {
    if (!url || typeof url !== 'string') return false;
    
    // 禁止javascript:和data:协议
    if (/^(javascript|data|vbscript):/i.test(url.trim())) {
        return false;
    }
    
    try {
        const urlObj = new URL(url);
        return ['http:', 'https:'].includes(urlObj.protocol);
    } catch (e) {
        return false;
    }
};

/**
 * 安全的设置innerHTML（自动XSS转义）
 * @param {HTMLElement} element - DOM元素
 * @param {string} content - 内容
 */
export const safeSetInnerHtml = (element, content) => {
    if (!element || !content) return;
    element.innerHTML = escapeHtml(content);
};

/**
 * 验证输入长度
 * @param {string} str - 输入字符串
 * @param {number} maxLen - 最大长度
 * @returns {boolean} 是否合法
 */
export const validateLength = (str, maxLen) => {
    if (!str || typeof str !== 'string') return false;
    return str.length <= maxLen;
};

/**
 * 过滤危险字符（用于用户输入）
 * @param {string} input - 用户输入
 * @returns {string} 过滤后的字符串
 */
export const sanitizeInput = (input) => {
    if (typeof input !== 'string') return input;
    
    // 移除script标签和事件处理器
    let sanitized = input
        .replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>/gi, '')
        .replace(/on\w+\s*=\s*["'][^"']*["']/gi, '')
        .replace(/on\w+\s*=\s*\S+/gi, '');
    
    // 限制长度
    if (sanitized.length > 10000) {
        sanitized = sanitized.substring(0, 10000);
    }
    
    return sanitized;
};

/**
 * 生成随机字符串（用于CSRF token等）
 * @param {number} length - 长度
 * @returns {string} 随机字符串
 */
export const generateRandomString = (length = 16) => {
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
    let result = '';
    const randomValues = new Uint32Array(length);
    window.crypto.getRandomValues(randomValues);
    
    for (let i = 0; i < length; i++) {
        result += chars.charAt(randomValues[i] % chars.length);
    }
    return result;
};

/**
 * 验证邮箱格式
 * @param {string} email - 邮箱地址
 * @returns {boolean} 是否合法
 */
export const isValidEmail = (email) => {
    if (!email || typeof email !== 'string') return false;
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
};

/**
 * 验证手机号格式（中国大陆）
 * @param {string} phone - 手机号
 * @returns {boolean} 是否合法
 */
export const isValidPhone = (phone) => {
    if (!phone || typeof phone !== 'string') return false;
    const phoneRegex = /^1[3-9]\d{9}$/;
    return phoneRegex.test(phone);
};

export default {
    escapeHtml,
    stripHtml,
    isValidUrl,
    safeSetInnerHtml,
    validateLength,
    sanitizeInput,
    generateRandomString,
    isValidEmail,
    isValidPhone
};
