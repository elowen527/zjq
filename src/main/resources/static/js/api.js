/* 数码潮玩盲盒系统 - 前端请求封装 */
const TOKEN_KEY = 'bb_token';
const USER_KEY = 'bb_user';

const api = axios.create({ baseURL: '', timeout: 15000 });

api.interceptors.request.use(config => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = 'Bearer ' + token;
  }
  return config;
});

api.interceptors.response.use(
  response => {
    const body = response.data;
    if (body && typeof body.code !== 'undefined') {
      if (body.code === 200) {
        return body.data;
      }
      ElementPlus.ElMessage.error(body.message || '操作失败');
      return Promise.reject(new Error(body.message || '操作失败'));
    }
    return body;
  },
  error => {
    const status = error.response ? error.response.status : 0;
    const body = error.response ? error.response.data : null;
    const message = (body && body.message)
      || (status === 401 ? '请先登录' : '网络异常，请稍后重试');
    if (status === 401) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      window.dispatchEvent(new CustomEvent('bb:unauthorized'));
    }
    ElementPlus.ElMessage.error(message);
    return Promise.reject(error);
  }
);

const Auth = {
  token() {
    return localStorage.getItem(TOKEN_KEY);
  },
  user() {
    try {
      return JSON.parse(localStorage.getItem(USER_KEY) || 'null');
    } catch (e) {
      return null;
    }
  },
  save(data) {
    localStorage.setItem(TOKEN_KEY, data.token);
    localStorage.setItem(USER_KEY, JSON.stringify(data.user));
  },
  clear() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  },
  isAdmin() {
    const user = this.user();
    return !!user && user.role === 'ADMIN';
  }
};

const AdminHomeUrl = window.location.origin + '/admin/index.html';

function formatTime(value) {
  if (!value) {
    return '-';
  }
  return String(value).replace('T', ' ').slice(0, 19);
}
