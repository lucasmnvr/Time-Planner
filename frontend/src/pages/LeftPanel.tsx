import {Avatar, Box, Button, Divider, Typography, Menu, MenuItem, IconButton} from "@mui/material";
import SunnyIcon from '@mui/icons-material/Sunny';
import RestaurantMenuIcon from "@mui/icons-material/RestaurantMenu";
import PeopleIcon from "@mui/icons-material/People";
import ChatIcon from "@mui/icons-material/Chat";
import {useNavigate} from "react-router-dom";
import QueryStatsIcon from '@mui/icons-material/QueryStats';
import MoreVertIcon from '@mui/icons-material/MoreVert';
import PersonIcon from '@mui/icons-material/Person';
import ColorLensIcon from '@mui/icons-material/ColorLens';
import SettingsIcon from '@mui/icons-material/Settings';
import LogoutIcon from '@mui/icons-material/Logout';
import {useState} from "react";
import {useAuth} from "../context/AuthContext.tsx";

export default function LeftPanel() {
    const navigate=useNavigate();
    const { logout } = useAuth();
    const storedUsername = localStorage.getItem('currentUsername') || 'User';
    const initial = storedUsername.charAt(0).toUpperCase();
    const [anchorEl, setAnchorEl]=useState<HTMLButtonElement | null>(null);

    const handleMenuOpen= (event: React.MouseEvent<HTMLButtonElement>) => {
        setAnchorEl(event.currentTarget);
    }

    const handleMenuClose = () => {
        setAnchorEl(null);
    };

    function handleLogOut()
    {
        localStorage.removeItem('currentUserId');
        localStorage.removeItem('currentUsername');
        logout();
        handleMenuClose();
        navigate("/login");
    }

    return (
        <Box sx={{width: '250px', backgroundColor: '#333', border: '1px straight blue', color: 'white', p: 2, display: 'flex', flexDirection: 'column'}}>
            <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center'}}>
                <Avatar sx={{marginRight: 2, bgcolor: '#006fa5'}}>{initial}</Avatar>
                <Typography sx={{font:"bold"}}>{storedUsername}</Typography>
                <IconButton sx={{ml: 'auto', color: 'white'}} onClick={handleMenuOpen}>
                    <MoreVertIcon/>
                </IconButton>
                <Menu open={Boolean(anchorEl)}
                      anchorEl={anchorEl}
                      onClose={handleMenuClose}
                      slotProps={{ paper: { sx: { bgcolor: '#3e3e3e', color: 'white' } } }}>
                    <MenuItem>
                        <Button variant="text" disabled startIcon={<PersonIcon />} fullWidth sx={{mt: 1, justifyContent: 'flex-start', color: 'white'}}>
                            Profile
                        </Button>
                    </MenuItem>
                    <MenuItem>
                        <Button variant="text" disabled startIcon={<ColorLensIcon />} fullWidth sx={{mt: 1, justifyContent: 'flex-start', color: 'white'}}>
                            Themes
                        </Button>
                    </MenuItem>
                    <MenuItem>
                        <Button variant="text" disabled startIcon={<SettingsIcon />} fullWidth sx={{mt: 1, justifyContent: 'flex-start', color: 'white'}}>
                            Settings
                        </Button>
                    </MenuItem>
                    <MenuItem>
                        <Button variant="contained" startIcon={<LogoutIcon />} onClick={handleLogOut} fullWidth sx={{mt: 1, justifyContent: 'flex-start', color: 'white'}}>
                            Log Out
                        </Button>
                    </MenuItem>
                </Menu>
            </Box>
            <Divider sx={{bgcolor: "gray", mt: 2, mb: 2}}/>
            <Button variant="contained" onClick={() => {navigate('/dashboard');}} fullWidth startIcon={<SunnyIcon />} sx={{ mt: 1, justifyContent: 'flex-start' }}>
                Day Overview
            </Button>
            <Button variant="contained" onClick={() => {navigate('/recipes');}} fullWidth startIcon={<RestaurantMenuIcon />} sx={{ mt: 1, justifyContent: 'flex-start'}}>
                Recipes
            </Button>
            <Button variant="text" disabled fullWidth startIcon={<QueryStatsIcon />} sx={{mt: 1, justifyContent: 'flex-start', color: 'gray'}}>
                Statistics
            </Button>
            <Button variant="text" disabled fullWidth startIcon={<PeopleIcon />} sx={{ mt: 1, justifyContent: 'flex-start', color: 'gray' }}>
                Friends
            </Button>
            <Button variant="text" disabled fullWidth startIcon={<ChatIcon />} sx={{ mt: 1, justifyContent: 'flex-start', color: 'gray' }}>
                Conversations
            </Button>
        </Box>
    )
}