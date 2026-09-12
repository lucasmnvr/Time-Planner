import { useState } from 'react';
import { useNavigate, Link, useLocation } from "react-router-dom";
import {
    Container, Typography, TextField, Button, Box, Paper, Snackbar, Alert, InputAdornment, IconButton,
    CircularProgress
} from '@mui/material';
import Visibility from '@mui/icons-material/Visibility';
import VisibilityOff from '@mui/icons-material/VisibilityOff';
import api from '../api/axios';

export default function Register() {
    const navigate=useNavigate();
    const location=useLocation();
    const initialEmail = location.state?.email || '';
    const initialStep = initialEmail ? 2 : 1;
    const [step, setStep] = useState<number>(initialStep);
    const [username, setUsername]=useState('');
    const [email, setEmail]=useState(initialEmail);
    const [password, setPassword]=useState('');
    const [otpCode, setOtpCode]=useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [isLoading, setIsLoading] = useState(false);
    const [openSnackbar, setOpenSnackbar] = useState(false);
    const [snackbarMessage, setSnackbarMessage] = useState('');
    const [snackbarSeverity, setSnackbarSeverity] = useState<'error' | 'success'>('error');

    const triggerSnackbar = (message: string, severity: 'error' | 'success' = 'error') => {
        setSnackbarMessage(message);
        setSnackbarSeverity(severity);
        setOpenSnackbar(true);
    };

    const handleRegister=async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setIsLoading(true);
        try {
            await api.post('/auth/register', {
                username: username,
                email: email,
                password: password
            });
            setStep(2);
            triggerSnackbar("Authentication code sent on email!", "success");
        }
        catch (error: any)
        {
            console.error("Error while registering account: ", error);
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
    };
    const handleVerify = async (e: React.FormEvent<HTMLFormElement>) => {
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
            await api.post('/auth/verify-register', { email, cleanOtp });
            triggerSnackbar("Account verified successfully", "success");
            setTimeout(() => {
                navigate('/login');
            }, 1500);
        }
        catch (error: any)
        {
            console.error("Error verifying account: ", error);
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
    };

    const handleResendCode = async () => {
        setIsLoading(true);
        try
        {
            await api.post('/auth/resend', { email });
            triggerSnackbar("Authentication code sent on email!", "success");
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
    };

    return (
        <Container maxWidth="xs" sx={{mt:15}}>
            <Paper elevation={3} sx={{p:4, display: 'flex', flexDirection: 'column', alignItems: 'center'}}>
                <Typography variant="h4" component="h1" gutterBottom>
                    Create Account
                </Typography>
                {step === 1 ? (
                    <Box component="form" onSubmit={handleRegister} sx={{width: '100%', mt: 2}}>
                        <TextField
                            margin="normal" required fullWidth label="Username"
                            value={username} onChange={(e) => setUsername(e.target.value)}
                            disabled={isLoading}
                        />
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
                            {isLoading ? "Sending Code" : "Register"}
                        </Button>
                        <Typography align="center">
                            Already registered? <Link to="/login" style={{ color: '#006fa5', textDecoration: 'none' }}>Sign in</Link>
                        </Typography>
                    </Box>
                ) : (
                    <Box component="form" onSubmit={handleVerify} sx={{ width: '100%', mt: 2 }}>
                        <Typography variant="body2" align="center" gutterBottom>
                            Sent a 6 digit code at <b>{email}</b> for activating the account
                        </Typography>
                        <TextField
                            margin="normal" required fullWidth label="Cod OTP"
                            value={otpCode} onChange={(e) => setOtpCode(e.target.value)}
                            sx={{ '& input': { textAlign: 'center', letterSpacing: '4px', fontSize: '1.2rem' } }}
                            disabled={isLoading}
                        />
                        <Button type="submit" fullWidth variant="contained" color="primary" sx={{ mt: 3, mb: 1 }} size="large" disabled={isLoading}>
                            {isLoading ? <CircularProgress size={24} color="inherit" sx={{ mr: 1 }} /> : null}
                            {isLoading ? "Confirming" : "Register"}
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