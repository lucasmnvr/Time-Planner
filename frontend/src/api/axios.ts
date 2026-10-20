import axios from 'axios'

const api=axios.create({
    baseURL: import.meta.env.VITE_API_URL,
    withCredentials: true
});

let currentAccessToken: string | null = null;

export const setAccessToken=(token: string | null) => {
    currentAccessToken=token;
}

api.interceptors.request.use(
    (config) => {
        if (currentAccessToken)
        {
            config.headers['Authorization']=`Bearer ${currentAccessToken}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

api.interceptors.response.use(
    (response) => response,
    async (error) => {
        const originalRequest=error.config;
        if (originalRequest.url?.includes('/auth/refresh')) {
            return Promise.reject(error);
        }
        if ((error.response?.status === 401 || error.response?.status === 403) && !originalRequest._retry)
        {
            originalRequest._retry=true;
            try
            {
                const response=await api.post('/auth/refresh');
                const newAccessToken = response.data.accessToken;
                setAccessToken(newAccessToken);
                originalRequest.headers['Authorization'] = `Bearer ${newAccessToken}`;
                return api(originalRequest);
            }
            catch (refreshError)
            {
                setAccessToken(null);
                window.location.href='/login';
                return Promise.reject(refreshError);
            }
        }
        return Promise.reject(error);
    }
);

export default api;