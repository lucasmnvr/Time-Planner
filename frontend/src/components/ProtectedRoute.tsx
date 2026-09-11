import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Box, CircularProgress } from '@mui/material';
import type { ReactNode } from 'react';

export const ProtectedRoute = ({children}: {children: ReactNode}) => {
    const { isAuthenticated, isLoading } = useAuth();
    if (isLoading)
    {
        return (
            <Box sx={{display:"flex", justifyContent:"center", alignItems:"center", height:"100vh"}}>
                <CircularProgress />
            </Box>
        );
    }
    if (!isAuthenticated)
    {
        return <Navigate to="/login" replace />;
    }
    return children;
}