import { useState, useEffect } from 'react';
import { useNavigate, Link } from "react-router-dom";
import {
    Container, Typography, TextField, Button, Box, Paper,
    Snackbar, Alert, InputAdornment, IconButton, Checkbox, FormControlLabel, CircularProgress
} from '@mui/material';
import Visibility from '@mui/icons-material/Visibility';
import VisibilityOff from '@mui/icons-material/VisibilityOff';
import api from '../api/axios';
import { useAuth } from '../context/AuthContext';

export default function Login() {
    const [step, setStep] = useState<number>(1);
    const [email, setEmail]=useState('');
    const [password, setPassword]=useState('');
    const [otpCode, setOtpCode] = useState('');
    const [rememberMe, setRememberMe] = useState(false);
    const [showPassword, setShowPassword] = useState(false);
    const [isLoading, setIsLoading] = useState(false);
    const [openSnackbar, setOpenSnackbar] = useState(false);
    const [snackbarMessage, setSnackbarMessage] = useState('');
    const [snackbarSeverity, setSnackbarSeverity] = useState<'error' | 'success'>('error');
    const navigate=useNavigate();
    const { login, isAuthenticated, isLoading: authLoading } = useAuth();

    useEffect(() => {
        if (!authLoading && isAuthenticated) {
            navigate('/dashboard', { replace: true });
        }
    }, [isAuthenticated, authLoading, navigate]);

    const triggerSnackbar = (message: string, severity: 'error' | 'success' = 'error') => {
        setSnackbarMessage(message);
        setSnackbarSeverity(severity);
        setOpenSnackbar(true);
    };

    async function handleLogin(e: React.FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setIsLoading(true);
        try
        {
            await api.post('/auth/login', {
                email: email,
                password: password
            });
            setStep(2);
            triggerSnackbar("Authentication code sent on email!", "success");
        }
        catch (error: any)
        {
            console.error("Error while initiating login: ", error);
            if (error.response?.data==='UNVERIFIED_ACCOUNT')
            {
                navigate('/register', { state: {email} });
            }
            else if (error.response)
            {
                triggerSnackbar(error.response.data);
            }
            else
            {
                triggerSnackbar("Network Error");
            }
        }
        finally
        {
            setIsLoading(false);
        }
    }

    async function handleVerifyLogin(e: React.FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setIsLoading(true);
        const cleanOtp = otpCode.trim();
        if (!/^\d{6}$/.test(cleanOtp)) {
            triggerSnackbar("OTP code must be exactly 6 digits!", "error");
            setIsLoading(false);
            return;
        }
        try
        {
            const response=await api.post('/auth/verify-login', {
                email: email,
                otpCode: cleanOtp,
                rememberMe: rememberMe
            });
            login(response.data.accessToken);
            localStorage.setItem('currentUserId', response.data.userId);
            localStorage.setItem('currentUsername', response.data.username);
            navigate('/dashboard');
        }
        catch (error: any)
        {
            console.error("Error verifying login: ", error);
            if (error.response)
            {
                triggerSnackbar(error.response.data);
            }
            else
            {
                triggerSnackbar("Network Error");
            }
        }
        finally
        {
            setIsLoading(false);
        }
    }

    async function handleResendCode() {
        setIsLoading(true);
        try
        {
            await api.post('/auth/resend', { email: email });
            triggerSnackbar("Authentication code sent on email!");
        }
        catch (error: any)
        {
            if (error.response)
            {
                triggerSnackbar(error.response.data);
            }
            else
            {
                triggerSnackbar("Network Error");
            }
        }
        finally
        {
            setIsLoading(false);
        }
    }

    return (
        <Container maxWidth="xs" sx={{mt:15}}>
            <Paper elevation={5} sx={{p:4, display: 'flex', flexDirection: 'column', alignItems: 'center'}}>
                <Typography variant="h4" component="h1" gutterBottom>
                    Log In
                </Typography>
                {step === 1 ? (
                    <Box component="form" onSubmit={handleLogin} sx={{width: '100%', mt: 2}}>
                        <TextField
                            margin="normal" required fullWidth label="Email" type="email"
                            value={email} onChange={(e) => setEmail(e.target.value)}
                            disabled={isLoading}
                        />
                        <TextField
                            margin="normal" required fullWidth label="Password"
                            type={showPassword ? 'text' : 'password'}
                            value={password} onChange={(e) => setPassword(e.target.value)}
                            disabled={isLoading}
                            slotProps={{
                                input: {
                                    endAdornment: (
                                        <InputAdornment position="end">
                                            <IconButton onClick={() => setShowPassword(!showPassword)} edge="end">
                                                {showPassword ? <VisibilityOff /> : <Visibility />}
                                            </IconButton>
                                        </InputAdornment>
                                    )
                                }
                            }}
                        />
                        <Button type="submit" fullWidth variant="contained" color="primary" sx={{ mt: 3, mb: 2 }} size="large">
                            {isLoading ? <CircularProgress size={24} color="inherit" sx={{ mr: 1 }} /> : null}
                            {isLoading ? "Sending Code" : "Log In"}
                        </Button>
                        <Typography align="center">
                            Not registered? <Link to="/register" style={{ color: '#006fa5', textDecoration: 'none' }}>Register here!</Link>
                        </Typography>
                    </Box>
                ) : (
                    <Box component="form" onSubmit={handleVerifyLogin} sx={{ width: '100%', mt: 2 }}>
                        <Typography variant="body2" align="center" gutterBottom>
                            Sent a 6 digit code at <b>{email}</b>.
                        </Typography>
                        <TextField
                            margin="normal" required fullWidth label="OTP Code"
                            value={otpCode} onChange={(e) => setOtpCode(e.target.value)}
                            sx={{
                                '& input': {
                                    textAlign: 'center',
                                    letterSpacing: '4px',
                                    fontSize: '1.2rem'
                                }
                            }}
                            disabled={isLoading}
                        />
                        <FormControlLabel
                            control={<Checkbox checked={rememberMe} onChange={(e) => setRememberMe(e.target.checked)} disabled={isLoading} />}
                            label="Remember Me"
                            sx={{ mt: 1 }}
                        />
                        <Button type="submit" fullWidth variant="contained" color="primary" sx={{ mt: 2, mb: 1 }} size="large" disabled={isLoading}>
                            {isLoading ? <CircularProgress size={24} color="inherit" sx={{ mr: 1 }} /> : null}
                            {isLoading ? "Confirming" : "Log In"}
                        </Button>
                        <Button
                            fullWidth
                            variant="text"
                            onClick={handleResendCode}
                            disabled={isLoading}
                            sx={{ color: '#333', fontWeight: 'bold', mt: 1, '&:hover': { backgroundColor: 'rgba(0,0,0,0.05)' } }}
                        >
                            Resend Code
                        </Button>
                    </Box>
                )}
            </Paper>
            <Snackbar open={openSnackbar} autoHideDuration={4000} onClose={() => setOpenSnackbar(false)}>
                <Alert severity={snackbarSeverity} variant="filled" onClose={() => setOpenSnackbar(false)}>
                    {snackbarMessage}
                </Alert>
            </Snackbar>
        </Container>
    );
}