import { useState } from 'react';
import { useNavigate, Link } from "react-router-dom";
import { Container, Typography, TextField, Button, Box, Paper, Snackbar, Alert, InputAdornment, IconButton } from '@mui/material';
import Visibility from '@mui/icons-material/Visibility';
import VisibilityOff from '@mui/icons-material/VisibilityOff';
import axios from "axios";

export default function Register() {
    const [username, setUsername]=useState('');
    const [email, setEmail]=useState('');
    const [password, setPassword]=useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [openSnackbar, setOpenSnackbar] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');
    const navigate=useNavigate();

    const handleRegister=async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        try {
            const response=await axios.post(`${import.meta.env.VITE_API_URL}/users/register`, {
                username: username,
                email: email,
                password: password
            });
            console.log("Account registered successfully!", response.data)
            navigate('/login');
        } catch (error) {
            console.error("Error while registering account: ", error);
            if (axios.isAxiosError(error) && error.response) {
                setErrorMessage(error.response.data);
            } else {
                setErrorMessage("Network Error. Is the backend running?");
            }
            setOpenSnackbar(true);
        }
    };

    return (
        <Container maxWidth="xs" sx={{mt:30}}>
            <Paper elevation={3} sx={{p:4, display: 'flex', flexDirection: 'column', alignItems: 'center'}}>
                <Typography variant="h4" component="h1" gutterBottom>
                    Create Account
                </Typography>
                <Box component="form" onSubmit={handleRegister} sx={{width: '100%', mt: 2}}>
                    <TextField
                        margin="normal" required fullWidth label="Username"
                        value={username} onChange={(e) => setUsername(e.target.value)}
                    />
                    <TextField
                        margin="normal" required fullWidth label="Email" type="email"
                        value={email} onChange={(e) => setEmail(e.target.value)}
                    />
                    <TextField
                        margin="normal" required fullWidth label="Password"
                        type={showPassword ? 'text' : 'password'}
                        value={password} onChange={(e) => setPassword(e.target.value)}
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
                        Register
                    </Button>
                    <Typography align="center">
                        Already registered? <Link to="/login" style={{ color: '#006fa5', textDecoration: 'none' }}>Sign in</Link>
                    </Typography>
                </Box>
            </Paper>
            <Snackbar open={openSnackbar} autoHideDuration={4000} onClose={() => setOpenSnackbar(false)}>
                <Alert severity="error" variant="filled">
                    {errorMessage}
                </Alert>
            </Snackbar>
        </Container>
    );
}