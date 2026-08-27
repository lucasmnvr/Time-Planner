import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { ThemeProvider, createTheme, CssBaseline } from '@mui/material';
import Home from './pages/Home';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Register from "./pages/Register.tsx";

export default function App() {
    const customGreyTheme = createTheme({
        palette: {
            primary: {
                main: '#607d8b',
                dark: '#455a64',
            },
            secondary: {
                main: '#9e9e9e',
            },
            background: {
                default: '#f4f6f8',
                paper: '#ffffff',
            },
        },
        shape: {
            borderRadius: 8,
        },
    });
    return (
        <ThemeProvider theme={customGreyTheme}>
            <CssBaseline />
            <BrowserRouter>
                <Routes>
                    <Route path="/" element={<Home />} />
                    <Route path="/login" element={<Login />} />
                    <Route path="/dashboard" element={<Dashboard />} />
                    <Route path="/register" element={<Register />} />
                </Routes>
            </BrowserRouter>
        </ThemeProvider>
  );
}