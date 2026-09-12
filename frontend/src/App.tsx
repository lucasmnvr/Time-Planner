import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { ThemeProvider, createTheme, CssBaseline } from '@mui/material';
import Home from './pages/Home';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Register from "./pages/Register.tsx";
import Recipes from "./pages/Recipes.tsx";
import {ProtectedRoute} from "./components/ProtectedRoute.tsx";
import {AuthProvider} from "./context/AuthContext.tsx";

export default function App() {
    const customGreyTheme = createTheme({
        palette: {
            primary: {
                main: '#006fa5',
                dark: '#004561',
            },
            secondary: {
                main: '#939393',
            },
            background: {
                default: '#2e2e2e',
                paper: '#979797',
            },
        },
        typography: {
            fontFamily: '"Inter", "Helvetica", "Arial", sans-serif',
            button: {
                textTransform: 'none'
            }
        },
        shape: {
            borderRadius: 8,
        },
    });
    return (
        <ThemeProvider theme={customGreyTheme}>
            <CssBaseline />
            <AuthProvider>
                <BrowserRouter>
                    <Routes>
                        <Route path="/" element={<Home />} />
                        <Route path="/login" element={<Login />} />
                        <Route path="/register" element={<Register />} />

                        <Route
                            path="/dashboard"
                            element={
                                <ProtectedRoute>
                                    <Dashboard />
                                </ProtectedRoute>
                            }
                        />
                        <Route
                            path="/recipes"
                            element={
                                <ProtectedRoute>
                                    <Recipes />
                                </ProtectedRoute>
                            }
                        />
                    </Routes>
                </BrowserRouter>
            </AuthProvider>
        </ThemeProvider>
  );
}