import axios from 'axios'
import qs from 'qs'

// 根据环境动态设置API地址
const getBaseURL = () => {
    const env = process.env.NODE_ENV;
    // 开发环境使用本地后端，避免CORS跨域问题
    if (env === 'development') {
        return 'http://127.0.0.1:8888/';
    }
    // 生产环境使用远程API
    return 'https://api.bizzan.one/';
};

export const BASEURL = getBaseURL();
axios.defaults.baseURL = BASEURL;

export const fetch = (url, params = {}) => {
    return new Promise((resolve, reject) => {
        axios.get(url, {
                params: params,
                timeout: 30000,
                // 防止缓存攻击
                headers: {
                    'Cache-Control': 'no-cache',
                    'Pragma': 'no-cache'
                }
            })
            .then(response => {
                // 验证响应数据类型
                if (!response || !response.data) {
                    reject(new Error('Invalid response'));
                    return;
                }
                resolve(response.data);
            })
            .catch(err => {
                // 不暴露详细错误信息
                console.error('Request failed:', url, err.message);
                reject(err);
            })
    })
}

export const post = (url, data = {}) => {
    return new Promise((resolve, reject) => {
        console.log('[HTTP POST]', url, data);
        axios.post(url, qs.stringify(data, { arrayFormat: 'repeat' }), {
            timeout: 30000,
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        })
            .then(response => {
                console.log('[HTTP RESPONSE]', url, response.data);
                resolve(response.data)
            })
            .catch(err => {
                console.error('[HTTP ERROR]', url, err.response ? err.response.status : 'N/A', (err.response && err.response.data) || err.message);
                reject(err);
            })
    })
}

export const postOut = (url, data = {}) => {
    return new Promise((resolve, reject) => {
        axios({
            method: 'post',
            url: url,
            data: qs.stringify(data, { arrayFormat: 'repeat' }),
            responseType: "blob",
            timeout: 30000
        })
        .then(response => {
            resolve(response.data)
        })
        .catch(err => {
            reject(err);
        })
    })
}

export const patch = (url, data = {}) => {
    return new Promise((resolve, reject) => {
        axios.patch(url, qs.stringify(data, { arrayFormat: 'repeat' }), {
            timeout: 30000
        })
            .then(response => {
                resolve(response.data)
            })
            .catch(err => {
                reject(err);
            })
    })
}

export const put = (url, data = {}) => {
    return new Promise((resolve, reject) => {
        axios.put(url, qs.stringify(data), {
            timeout: 30000
        })
            .then(response => {
                resolve(response.data)
            })
            .catch(err => {
                reject(err);
            })
    })
}

export const postConfig = (url, data = {}, config) => {
    return new Promise((resolve, reject) => {
        // 使用Object.assign代替展开运算符，兼容Webpack 3
        axios.post(url, data, Object.assign({}, config, {
            timeout: 30000
        }))
            .then(response => {
                resolve(response.data)
            })
            .catch(err => {
                reject(err);
            })
    })
}
