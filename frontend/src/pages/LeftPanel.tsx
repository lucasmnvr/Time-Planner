import {Avatar, Box, Button, Divider, Typography} from "@mui/material";
import ViewDayIcon from "@mui/icons-material/ViewDay";
import RestaurantMenuIcon from "@mui/icons-material/RestaurantMenu";
import PeopleIcon from "@mui/icons-material/People";
import ChatIcon from "@mui/icons-material/Chat";
import {useNavigate} from "react-router-dom";

export default function LeftPanel() {
    const userString = localStorage.getItem('currentUser');
    const currentUser = userString ? JSON.parse(userString) : null;
    const navigate=useNavigate();

    return (
        <Box sx={{width: '250px', backgroundColor: '#333', border: '1px straight blue', color: 'white', p: 2, display: 'flex', flexDirection: 'column'}}>
            <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center'}}>
                <Avatar sx={{marginRight: 2, bgcolor: '#006fa5'}}>{currentUser.username[0].toUpperCase()}</Avatar>
                <Typography sx={{font:"bold"}}>{currentUser.username}</Typography>
            </Box>
            <Divider sx={{bgcolor: "gray", mt: 2, mb: 2}}/>
            <Button variant="contained" onClick={() => {navigate('/dashboard');}} fullWidth startIcon={<ViewDayIcon />} sx={{ mt: 1, justifyContent: 'flex-start' }}>
                Day Overview
            </Button>
            <Button variant="contained" onClick={() => {navigate('/recipes');}} fullWidth startIcon={<RestaurantMenuIcon />} sx={{ mt: 1, justifyContent: 'flex-start'}}>
                Recipes
            </Button>
            <Button variant="text" disabled fullWidth startIcon={<PeopleIcon />} sx={{ mt: 1, justifyContent: 'flex-start', color: 'gray' }}>
                Friends
            </Button>
            <Button variant="text" disabled fullWidth startIcon={<ChatIcon />} sx={{ mt: 1, justifyContent: 'flex-start', color: 'gray' }}>
                Conversations
            </Button>
            <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'stretch', mt: 'auto'}}>
                <Button variant='contained' sx={{mr: 2}} disabled>
                    Themes
                </Button>
                <Button variant='contained' disabled>
                    Settings
                </Button>
            </Box>
        </Box>
    )
}