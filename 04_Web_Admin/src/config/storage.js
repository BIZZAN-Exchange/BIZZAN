/**
 * 存储localStorage - 简化版本(不使用加密,避免兼容性问题)
 */

/**
 * 存储localStorage
 */
export const setStore = (name, content) => {
	if (!name) return;
	if (typeof content !== 'string') {
		content = JSON.stringify(content);
	}
	window.localStorage.setItem(name, content);
}

/**
 * 获取localStorage
 */
export const getStore = name => {
	if (!name) return;
	const value = window.localStorage.getItem(name);
	if (!value) return null;
	return value;
}

/**
 * 删除localStorage
 */
export const removeStore = name => {
	if (!name) return;
	window.localStorage.removeItem(name);
}

/**
 * 清空所有localStorage
 */
export const clearAllStore = () => {
	window.localStorage.clear();
}