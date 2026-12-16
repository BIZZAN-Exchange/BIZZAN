/**
 * 安全工具函数
 * 提供XSS防护、输入验证等功能
 */

/**
 * XSS转义函数
 * 将特殊字符转换为HTML实体
 */
export const escapeHtml = (str) => {
    if (typeof str !== 'string') return str;
    return str
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#x27;')
        .replace(/\//g, '&#x2F;');
};

/**
 * 去除HTML标签
 */
export const stripHtml = (html) => {
    if (typeof html !== 'string') return '';
    return html.replace(/<[^>]*>/g, '');
};

/**
 * 验证URL格式
 */
export const isValidUrl = (url) => {
    try {
        const urlObj = new URL(url);
        return ['http:', 'https:'].includes(urlObj.protocol);
    } catch (e) {
        return false;
    }
};

/**
 * 安全的设置innerHTML
 * 先对内容进行XSS转义
 */
export const safeSetInnerHtml = (element, content) => {
    if (!element || !content) return;
    element.innerHTML = escapeHtml(content);
};

/**
 * 验证输入长度
 */
export const validateLength = (str, maxLen) => {
    if (!str) return false;
    return str.length <= maxLen;
};

/**
 * 过滤危险字符
 */
export const sanitizeInput = (input) => {
    if (typeof input !== 'string') return input;
    // 移除script标签和事件处理器
    return input
        .replace(/<script\b[^<]*(?:(?!<\/script>)<[^<]*)*<\/script>/gi, '')
        .replace(/on\w+\s*=\s*["'][^"']*["']/gi, '')
        .replace(/on\w+\s*=\s*\S+/gi, '');
};

/**
 * 生成随机字符串
 */
export const generateRandomString = (length = 16) => {
    const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
    let result = '';
    for (let i = 0; i < length; i++) {
        result += chars.charAt(Math.floor(Math.random() * chars.length));
    }
    return result;
};

export default {
    escapeHtml,
    stripHtml,
    isValidUrl,
    safeSetInnerHtml,
    validateLength,
    sanitizeInput,
    generateRandomString
};
