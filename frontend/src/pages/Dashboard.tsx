import {Box, Button, Divider, Avatar, Typography, IconButton, Paper, TextField} from "@mui/material";
import axios from "axios";
import {useEffect, useState} from "react";

import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import CalendarMonthIcon from '@mui/icons-material/CalendarMonth';
import ViewDayIcon from '@mui/icons-material/ViewDay';
import RestaurantMenuIcon from '@mui/icons-material/RestaurantMenu';
import PeopleIcon from '@mui/icons-material/People';
import ChatIcon from '@mui/icons-material/Chat';
import AddIcon from '@mui/icons-material/Add';

import PriorityHighIcon from '@mui/icons-material/PriorityHigh';
import CheckIcon from '@mui/icons-material/Check';

export default function Dashboard() {

    const [dayData, setDayData] = useState<any>(null);
    const [currentDate, setCurrentDate]=useState(new Date());
    const [isEditingMark, setIsEditingMark] = useState(false);
    const userString = localStorage.getItem('currentUser');
    const currentUser = userString ? JSON.parse(userString) : null;

    useEffect(() => {
        async function fetchDay() {
            if (!currentUser) return;
            try
            {
                const dateString=currentDate.toISOString().split('T')[0];
                const response=await axios.get(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/days?date=${dateString}`);
                setDayData(response.data);
            }
            catch (error)
            {
                if (axios.isAxiosError(error) && error.response)
                {
                    if (error.response.status===404 || error.response.status===400)
                    {
                        try
                        {
                            const dateString=currentDate.toISOString().split('T')[0];
                            const response=await axios.post(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/days?date=${dateString}`);
                            setDayData(response.data);
                        }
                        catch (error)
                        {
                            console.error("Error while retrieving day: ", error);
                        }
                    }
                }
            }
        }
        fetchDay();
    }, [currentDate]);

    function previousDay() {
        const prevDay=new Date(currentDate);
        prevDay.setDate(prevDay.getDate()-1);
        setCurrentDate(prevDay);
    }

    function nextDay() {
        const prevDay=new Date(currentDate);
        prevDay.setDate(prevDay.getDate()+1);
        setCurrentDate(prevDay);
    }

    const handleUpdateStat = async (statName: string, value: string) => {
        if (!dayData || !currentUser) return;
        const numericValue = parseFloat(value) || 0;
        try
        {
            const response = await axios.put(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/days/${dayData.id}/${statName}?value=${numericValue}`);
            setDayData(response.data);
        }
        catch (error)
        {
            console.error(`Error when updating ${statName}: `, error);
        }
    };

    const handleUpdateMark = async (markName: string) => {
        if (!dayData || !currentUser) return;
        try
        {
            const response = await axios.put(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/days/${dayData.id}/mark?value=${markName}`);
            setDayData(response.data);
            setIsEditingMark(false);
        }
        catch (error)
        {
            console.error("Error when updating mark: ", error);
        }
    }

    const renderMarkIcon = (mark: string, onClick?: () => void) => {
        const props = {onClick, sx: {cursor: 'pointer', fontSize: 45, transition: 'transform 0.2s', '&:hover': {transform: 'scale(1.1)'}}};
        if (mark=='GOOD') return <CheckIcon {...props} sx={{...props.sx, color: '#4caf50'}}/>
        else if (mark=='BAD') return <PriorityHighIcon {...props} sx={{...props.sx, color: '#f44336'}} />;
        return (
            <Typography onClick={onClick} sx={{...props.sx, color: 'gray', fontSize:45, fontWeight:'bold', lineHeight: 1, userSelect: 'none'}}>
                ~
            </Typography>
        )
    }

    const formattedDate = currentDate.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });

    return (
        <Box sx={{display: 'flex', height: '100vh'}}>
            <Box sx={{width: '250px', backgroundColor: '#333', border: '1px straight blue', color: 'white', p: 2, display: 'flex', flexDirection: 'column'}}>
                <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center'}}>
                    <Avatar sx={{marginRight: 2, bgcolor: '#006fa5'}}>{currentUser.username[0].toUpperCase()}</Avatar>
                    <Typography sx={{font:"bold"}}>{currentUser.username}</Typography>
                </Box>
                <Divider sx={{bgcolor: "gray", mt: 2, mb: 2}}/>
                <Button variant="contained" fullWidth startIcon={<ViewDayIcon />} sx={{ mt: 1, justifyContent: 'flex-start' }}>
                    Day Overview
                </Button>
                <Button variant="text" disabled fullWidth startIcon={<RestaurantMenuIcon />} sx={{ mt: 1, justifyContent: 'flex-start', color: 'gray' }}>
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
            <Box sx={{ flexGrow: 1, p: 4, backgroundColor: '#2e2e2e', color: 'white', overflowY: 'auto' }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #555', pb: 2, mb: 2 }}>
                    <Typography variant="h6" color="secondary">
                        Dashboard &gt; <span style={{ color: 'white', fontWeight: 'bold' }}>Day Overiew</span>
                    </Typography>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                        <Box>
                            <IconButton onClick={previousDay} sx={{ color: 'white' }}><ChevronLeftIcon /></IconButton>
                            <Button variant="outlined" startIcon={<CalendarMonthIcon />} sx={{ color: 'white' }}>
                                {formattedDate}
                            </Button>
                            <IconButton onClick={nextDay} sx={{ color: 'white' }}><ChevronRightIcon /></IconButton>
                        </Box>
                    </Box>
                </Box>
                {dayData ? (
                    <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                        <Paper sx={{ p: 3, backgroundColor: '#3e3e3e', color: 'white', width: '100%' }}>
                            <Typography variant="h6" gutterBottom>Insight</Typography>
                            <Box sx={{ display: 'flex', alignItems: 'center', width: '100%' }}>
                                {(() => {
                                    const customInputStyle = {
                                        width: '75px',
                                        '& .MuiInputBase-input': { color: 'white', textAlign: 'center', padding: '6px' },
                                        '& .MuiOutlinedInput-root': {
                                            '& fieldset': { borderColor: '#777' },
                                            '&:hover fieldset': { borderColor: '#aaa' },
                                            '&.Mui-focused fieldset': { borderColor: '#006fa5' },
                                        }
                                    };
                                    return (
                                        <>
                                            <Box sx={{flex: 1, display: 'flex', justifyContent: 'flex-start'}}>
                                                <Box sx={{display: 'grid', gridTemplateColumns: '150px 150px', rowGap: 2, columnGap: 3}} >
                                                    <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                                                        <Typography sx={{ width: '65px' }}>Calories:</Typography>
                                                        <TextField
                                                            variant="outlined" size="small"
                                                            key={`cal-${dayData.calories}`}
                                                            defaultValue={dayData.calories || 0}
                                                            onBlur={(e) => handleUpdateStat('calories', e.target.value)}
                                                            onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                            sx={customInputStyle}
                                                        />
                                                    </Box>
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                        <Typography sx={{ width: '60px' }}>Protein:</Typography>
                                                        <TextField
                                                            variant="outlined" size="small"
                                                            key={`prot-${dayData.protein}`}
                                                            defaultValue={dayData.protein || 0}
                                                            onBlur={(e) => handleUpdateStat('protein', e.target.value)}
                                                            onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                            sx={customInputStyle}
                                                        />
                                                    </Box>
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                        <Typography sx={{ width: '65px' }} >Carbs:</Typography>
                                                        <TextField
                                                            variant="outlined" size="small"
                                                            key={`carb-${dayData.carbs}`}
                                                            defaultValue={dayData.carbs || 0}
                                                            onBlur={(e) => handleUpdateStat('carbs', e.target.value)}
                                                            onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                            sx={customInputStyle}
                                                        />
                                                    </Box>
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                        <Typography sx={{ width: '60px' }}>Fats:</Typography>
                                                        <TextField
                                                            variant="outlined" size="small"
                                                            key={`fat-${dayData.fats}`}
                                                            defaultValue={dayData.fats || 0}
                                                            onBlur={(e) => handleUpdateStat('fats', e.target.value)}
                                                            onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                            sx={customInputStyle}
                                                        />
                                                    </Box>
                                                </Box>
                                            </Box>
                                            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', backgroundColor: '#2e2e2e', p: 1, borderRadius: 2, minWidth: '150px' }}>
                                                {isEditingMark ? (
                                                    <Box sx={{ display: 'flex', gap: 2 }}>
                                                        {renderMarkIcon('GOOD', () => handleUpdateMark('GOOD'))}
                                                        {renderMarkIcon('MEDIUM', () => handleUpdateMark('MEDIUM'))}
                                                        {renderMarkIcon('BAD', () => handleUpdateMark('BAD'))}
                                                    </Box>
                                                ) : (
                                                    renderMarkIcon(dayData.mark || 'MEDIUM', () => setIsEditingMark(true))
                                                )}
                                            </Box>
                                            <Box sx={{flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: 2 }}>
                                                <Box sx={{display: 'flex', alignItems: 'center', gap: 1 }}>
                                                    <Typography>Weight:</Typography>
                                                    <TextField
                                                        variant="outlined" size="small"
                                                        key={`weight-${dayData.weight}`}
                                                        defaultValue={dayData.weight || 0}
                                                        onBlur={(e) => handleUpdateStat('weight', e.target.value)}
                                                        onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                        sx={customInputStyle}
                                                    />
                                                    <Typography>kg</Typography>
                                                </Box>
                                                <Box sx={{display: 'flex', alignItems: 'center', gap: 1 }}>
                                                    <Typography sx={{ fontWeight: 'bold', color: '#006fa5' }}>Steps:</Typography>
                                                    <TextField
                                                        variant="outlined" size="small"
                                                        key={`step-${dayData.steps}`}
                                                        defaultValue={dayData.steps || 0}
                                                        onBlur={(e) => handleUpdateStat('steps', e.target.value)}
                                                        onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                        sx={{ ...customInputStyle, '& .MuiInputBase-input': { color: '#006fa5', fontWeight: 'bold', textAlign: 'center', padding: '6px' } }}
                                                    />
                                                </Box>
                                            </Box>
                                        </>
                                    );
                                })()}
                            </Box>
                        </Paper>
                        <Paper sx={{ p: 3, backgroundColor: '#3e3e3e', color: 'white', minHeight: '300px', flex: 1 }}>
                            <Box sx={{display:'flex', flexDirection:'row'}}>
                                <Typography variant="h6" gutterBottom>Tasks</Typography>
                                <IconButton aria-label="add" sx={{color: "white", ml:"auto"}}>
                                    <AddIcon />
                                </IconButton>
                            </Box>
                        </Paper>
                        <Paper sx={{ p: 3, backgroundColor: '#3e3e3e', color: 'white', minHeight: '300px', flex: 1 }}>
                            <Typography variant="h6" gutterBottom>Notes</Typography>
                            <TextField
                                fullWidth
                                multiline
                                rows={8}
                                variant="outlined"
                                placeholder="Whatever..."
                                sx={{ backgroundColor: '#4a4a4a', borderRadius: 1, input: { color: 'white' } }}
                            />
                        </Paper>
                    </Box>
                ) : (
                    <Typography>Loading day data...</Typography>
                )}
            </Box>
        </Box>
    )
}