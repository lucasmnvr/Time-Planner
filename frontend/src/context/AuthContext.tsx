import { createContext, useContext, useState, useEffect } from 'react';
import type { ReactNode } from 'react';
import api, { setAccessToken } from '../api/axios';

interface AuthContextType {
    isAuthenticated: boolean;
    isLoading: boolean;
    login: (token: string) => void;
    logout: () => void;
}

const AuthContext=createContext<AuthContextType | undefined>(undefined);

export const AuthProvider=({children}: {children: ReactNode}) => {
    const [isAuthenticated, setIsAuthenticated]=useState<boolean>(false);
    const [isLoading, setIsLoading]=useState<boolean>(true);

    useEffect(()=> {
        const checkAuth=async () => {
            try
            {
                const response=await api.post('/auth/refresh');
                const newAccessToken=response.data.accessToken;
                setAccessToken(newAccessToken);
                localStorage.setItem('currentUserId', String(response.data.userId));
                localStorage.setItem('currentUsername', String(response.data.username));
                setIsAuthenticated(true);
            }
            catch (error)
            {
                setAccessToken(null);
                setIsAuthenticated(false);
            }
            finally
            {
                setIsLoading(false);
            }
        };
        checkAuth();
    }, []);

    const login=(token: string) => {
        setAccessToken(token);
        setIsAuthenticated(true);
    };

    const logout = async () => {
        try
        {
            await api.post('/auth/logout');
        }
        catch (error)
        {
            console.error("Logout failed on server, cleaning local state anyway", error);
        }
        finally
        {
            setAccessToken(null);
            setIsAuthenticated(false);
            localStorage.removeItem('currentUserId');
            localStorage.removeItem('currentUsername');
        }
    };

    return (
        <AuthContext.Provider value={{ isAuthenticated, isLoading, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error("useAuth needs to be used inside an AuthProvider");
    }
    return context;
};