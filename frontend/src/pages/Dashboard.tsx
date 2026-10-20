import {
    Box, Button, Divider, Typography, IconButton, Paper, TextField, Dialog, DialogTitle, DialogContent,
    DialogActions, Tabs, Tab, FormControl, InputLabel, Select, MenuItem, Snackbar, Alert
} from "@mui/material";
import axios from "axios";
import api from "../api/axios";
import {useEffect, useState} from "react";

import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import CalendarMonthIcon from '@mui/icons-material/CalendarMonth';
import AddIcon from '@mui/icons-material/Add';
import PriorityHighIcon from '@mui/icons-material/PriorityHigh';
import CheckIcon from '@mui/icons-material/Check';
import DeleteIcon from '@mui/icons-material/Delete';
import EditIcon from '@mui/icons-material/Edit';

import { Popover } from '@mui/material';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import { DateCalendar } from '@mui/x-date-pickers/DateCalendar';
import dayjs from 'dayjs';
import LeftPanel from "./LeftPanel.tsx";

const darkTheme = createTheme({
    palette: {
        mode: 'dark',
        primary: {
            main: '#006fa5',
        },
        background: {
            paper: '#2e2e2e',
        }
    },
});

interface EditValuesType {
    calories: number | string;
    protein: number | string;
    carbs: number | string;
    fats: number | string;
    weight: number | string;
    steps: number | string;
    notes: string;
}

export default function Dashboard() {

    const [dayData, setDayData] = useState<any>(null);
    const [currentDate, setCurrentDate]=useState(new Date());
    const [isEditingMark, setIsEditingMark] = useState(false);
    const currentUserId = localStorage.getItem('currentUserId');
    const [anchorEl, setAnchorEl]=useState<HTMLButtonElement | null>(null);

    const [editValues, setEditValues] = useState<any>({
        calories: 0, protein: 0, carbs: 0, fats: 0, weight: 0, steps: 0, notes: ''
    });

    const [toast, setToast] = useState<{ open: boolean; message: string; severity: 'error' | 'success' }>({
        open: false, message: '', severity: 'success'
    });

    const [tasks, setTasks] = useState<any[]>([]);
    const [openTaskModal, setOpenTaskModal] = useState(false);
    const [taskStart, setTaskStart] = useState('');
    const [taskEnd, setTaskEnd] = useState('');
    const [taskDesc, setTaskDesc]= useState('');
    const [editingTaskId, setEditingTaskId] = useState<number | null>(null);

    const [meals, setMeals] = useState<any[]>([]);
    const [savedRecipes, setSavedRecipes] = useState<any[]>([]);
    const [quickRecipes, setQuickRecipes] = useState<any[]>([]);
    const [openMealModal, setOpenMealModal] = useState(false);
    const [mealTab, setMealTab] = useState(0);
    const [selectedRecipeId, setSelectedRecipeId] = useState<number | ''>('');
    const [mealServings, setMealServings] = useState<number>(1);
    const [newQuickTitle, setNewQuickTitle] = useState('');
    const [newQuickCalories, setNewQuickCalories] = useState(0);
    const [newQuickProtein, setNewQuickProtein] = useState(0);
    const [newQuickCarbs, setNewQuickCarbs] = useState(0);
    const [newQuickFats, setNewQuickFats] = useState(0);

    const handleCalendarOpen = (event: React.MouseEvent<HTMLButtonElement>) => {
        setAnchorEl(event.currentTarget);
    }

    const handleCalendarClose = () => {
        setAnchorEl(null);
    };

    const handleDateChange = (newDate: any) => {
        if (newDate) {
            setCurrentDate(newDate.toDate());
            handleCalendarClose();
        }
    }

    const handleCloseToast = (_event?: React.SyntheticEvent | Event, reason?: string) => {
        if (reason === 'clickaway') {
            return;
        }
        setToast((prev) => ({ ...prev, open: false }));
    };

    const showToast = (message: string, severity: 'error' | 'success' = 'error') => {
        setToast({ open: true, message, severity });
    };

    useEffect(() => {
        if (dayData) {
            setEditValues({
                calories: dayData.calories || 0,
                protein: dayData.protein || 0,
                carbs: dayData.carbs || 0,
                fats: dayData.fats || 0,
                weight: dayData.weight || 0,
                steps: dayData.steps || 0,
                notes: dayData.notes || ''
            });
        }
    }, [dayData]);

    useEffect(() => {
        async function fetchDay() {
            if (!currentUserId) return;
            try
            {
                let currentDay=null;
                const dateString=currentDate.toISOString().split('T')[0];
                try
                {
                    const response=await api.get(`/users/${currentUserId}/days?date=${dateString}`);
                    currentDay=response.data;
                }
                catch (error)
                {
                    if (axios.isAxiosError(error) && error.response && (error.response.status===404 || error.response.status===400))
                    {
                        const response=await api.post(`/users/${currentUserId}/days?date=${dateString}`);
                        currentDay=response.data;
                    }
                    else
                    {
                        console.error("Critical error fetching day:", error);
                        showToast("Failed to fetch initial day data");
                    }
                }
                if (currentDay)
                {
                    setDayData(currentDay);
                    const tasksResponse= await api.get(`/users/${currentUserId}/days/${currentDay.id}/tasks`);
                    setTasks(tasksResponse.data);
                    const mealsResponse=await api.get(`/users/${currentUserId}/days/${currentDay.id}/meals`);
                    setMeals(mealsResponse.data);
                }
            }
            catch (error)
            {
                console.error("Error while fetching tasks or meals: ", error);
                showToast("Failed to load tasks or meals");
            }
        }
        fetchDay();
    }, [currentDate]);

    useEffect(() => {
        async function fetchRecipeLists() {
            if (!currentUserId) return;
            try
            {
                const recRes = await api.get(`/users/${currentUserId}/recipes`);
                setSavedRecipes(recRes.data);

                const quickRes = await api.get(`/users/${currentUserId}/recipes/quick`);
                setQuickRecipes(quickRes.data);
            }
            catch (error)
            {
                console.error("Error fetching recipes for meals: ", error);
            }
        }
        fetchRecipeLists();
    }, []);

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

    const handleInputChange = (field: keyof EditValuesType, value: string) => {
        setEditValues((prev: EditValuesType) => ({ ...prev, [field]: value }));
    };

    const handleUpdateStat = async (statName: keyof EditValuesType, value: string) => {
        if (!dayData || !currentUserId) return;
        const isFloatStat = statName === 'weight';
        const regex = isFloatStat ? /^-?\d*(\.\d+)?$/ : /^-?\d+$/;

        if (!regex.test(value)) {
            showToast(`Invalid format for ${statName}. Please enter a valid number.`);
            setEditValues((prev: EditValuesType) => ({ ...prev, [statName]: dayData[statName] }));
            return;
        }

        const numericValue = parseFloat(value) || 0;
        if (numericValue < 0) {
            showToast(`${statName} cannot be negative.`);
            setEditValues((prev: EditValuesType) => ({ ...prev, [statName]: dayData[statName] }));
            return;
        }
        try
        {
            const response = await api.put(`/users/${currentUserId}/days/${dayData.id}/${statName}?value=${numericValue}`);
            setDayData(response.data);
            showToast(`${statName} updated`, 'success');
        }
        catch (error)
        {
            console.error(`Error when updating ${statName}: `, error);
            if (axios.isAxiosError(error))
            {
                const errorMsg = error.response?.data || `Failed to update ${statName}`;
                showToast(typeof errorMsg === 'string' ? errorMsg : "Invalid request");
            }
            else
            {
                showToast("An unexpected error occurred");
            }
            setEditValues((prev: EditValuesType) => ({ ...prev, [statName]: dayData[statName] }));
        }
    };

    const handleUpdateMark = async (markName: string) => {
        if (!dayData || !currentUserId) return;
        try
        {
            const response = await api.put(`/users/${currentUserId}/days/${dayData.id}/mark?value=${markName}`);
            setDayData(response.data);
            setIsEditingMark(false);
            showToast(`Day marked as ${markName}`, 'success');
        }
        catch (error)
        {
            console.error("Error when updating mark: ", error);
            showToast("Failed to update mark");
        }
    }

    const handleUpdateNotes = async (noteMessage: string) => {
        if (!dayData || !currentUserId) return;
        try
        {
            const response = await api.put(`/users/${currentUserId}/days/${dayData.id}/notes`, { notes: noteMessage });
            setDayData(response.data);
            setIsEditingMark(false);
            showToast('Notes saved', 'success');
        }
        catch (error)
        {
            console.error("Error when updating notes: ", error);
            showToast("Failed to save notes");
            setEditValues((prev: EditValuesType) => ({ ...prev, notes: dayData.notes }));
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

    const openEditModal = (task: any) => {
        setEditingTaskId(task.id);
        setTaskStart(task.startTime.substring(0, 5));
        setTaskEnd(task.endTime.substring(0, 5));
        setTaskDesc(task.description);
        setOpenTaskModal(true);
    }

    const closeTaskModal = () => {
        setOpenTaskModal(false);
        setEditingTaskId(null);
        setTaskStart('');
        setTaskEnd('');
        setTaskDesc('');
    }

    async function saveTask() {
        if (!dayData || !currentUserId) return;
        try
        {
            const payload={ start: taskStart, end: taskEnd, description: taskDesc };
            if (editingTaskId)
            {
                const response = await api.put(`/users/${currentUserId}/days/${dayData.id}/tasks/${editingTaskId}`, payload);
                setTasks(tasks.map(t=> t.id===editingTaskId ? response.data : t));
                showToast("Task updated", 'success');
            }
            else
            {
                const response = await api.post(`/users/${currentUserId}/days/${dayData.id}/tasks`, payload);
                setTasks([...tasks, response.data]);
                showToast("Task added", 'success');
            }
            closeTaskModal();
        }
        catch (error)
        {
            console.error("Error when saving new task: ", error);
            if (axios.isAxiosError(error))
            {
                const errorMsg = error.response?.data || "Failed to save task";
                showToast(typeof errorMsg === 'string' ? errorMsg : "Invalid request");
            }
            else
            {
                showToast("An unexpected error occurred");
            }
        }
    }

    async function deleteTask(taskId: number) {
        if (!dayData || !currentUserId) return;
        try
        {
            await api.delete(`/users/${currentUserId}/days/${dayData.id}/tasks/${taskId}`);
            setTasks(tasks.filter(task=>task.id!==taskId));
            showToast("Task deleted", 'success');
        }
        catch (error)
        {
            console.error("Error when deleting task: ", error);
            showToast("Failed to delete task");
        }
    }

    const handleMealTabChange = (_event: React.SyntheticEvent, newValue: number) => {
        setMealTab(newValue);
        setSelectedRecipeId('');
    };

    async function addMeal() {
        if (!dayData || !currentUserId) return;
        if (mealTab !== 2 && !selectedRecipeId) {
            showToast("Please select a recipe");
            return;
        }
        if (mealServings <= 0) {
            showToast("Servings must be a positive number");
            return;
        }
        try
        {
            let finalRecipeId = selectedRecipeId;
            if (mealTab === 2)
            {
                if (!newQuickTitle.trim()) {
                    showToast("Please enter an item name");
                    return;
                }
                const recipePayload = {
                    title: newQuickTitle,
                    ingredients: "N/A",
                    preparation: "N/A",
                    calories: newQuickCalories,
                    protein: newQuickProtein,
                    carbs: newQuickCarbs,
                    fats: newQuickFats,
                    is_recipe: false
                };
                const resRecipe = await api.post(`/users/${currentUserId}/recipes`, recipePayload);
                finalRecipeId = resRecipe.data.id;
                setQuickRecipes([...quickRecipes, resRecipe.data]);
            }
            const mealPayload = {
                recipeId: finalRecipeId,
                servings: mealTab === 2 ? 1 : mealServings
            };
            const response = await api.post(`/users/${currentUserId}/days/${dayData.id}/meals`, mealPayload);
            setMeals([...meals, response.data]);
            const newMeal = response.data;

            const newCalories = Math.max(0, dayData.calories) + (newMeal.recipe.calories * newMeal.servings);
            const newProtein = Math.max(0, dayData.protein) + (newMeal.recipe.protein * newMeal.servings);
            const newCarbs = Math.max(0, dayData.carbs) + (newMeal.recipe.carbs * newMeal.servings);
            const newFats = Math.max(0, dayData.fats) + (newMeal.recipe.fats * newMeal.servings);
            const updatedDay = {
                ...dayData,
                calories: newCalories,
                protein: newProtein,
                carbs: newCarbs,
                fats: newFats
            };
            setDayData(updatedDay);
            setEditValues({
                ...editValues,
                calories: newCalories,
                protein: newProtein,
                carbs: newCarbs,
                fats: newFats
            });
            await api.put(`/users/${currentUserId}/days/${dayData.id}/macros`, {
                calories: newCalories, protein: newProtein, carbs: newCarbs, fats: newFats
            });
            showToast("Meal added", 'success');
            setOpenMealModal(false);
            setNewQuickTitle(''); setNewQuickCalories(0); setNewQuickProtein(0); setNewQuickCarbs(0); setNewQuickFats(0);
            setSelectedRecipeId(''); setMealServings(1);
        }
        catch (error)
        {
            console.error("Error adding meal: ", error);
            if (axios.isAxiosError(error))
            {
                const errorMsg = error.response?.data || "Failed to add meal";
                showToast(typeof errorMsg === 'string' ? errorMsg : "Invalid request");
            }
            else
            {
                showToast("An unexpected error occurred");
            }
        }
    }

    async function deleteMeal(mealId: number) {
        if (!dayData || !currentUserId) return;
        try
        {
            const mealToDelete = meals.find(m => m.id === mealId);
            await api.delete(`/users/${currentUserId}/days/${dayData.id}/meals/${mealId}`);
            setMeals(meals.filter(m => m.id !== mealId));
            if (mealToDelete) {
                const newCalories = Math.max(0, Math.max(0, dayData.calories) - (mealToDelete.recipe.calories * mealToDelete.servings));
                const newProtein = Math.max(0, Math.max(0, dayData.protein) - (mealToDelete.recipe.protein * mealToDelete.servings));
                const newCarbs = Math.max(0, Math.max(0, dayData.carbs) - (mealToDelete.recipe.carbs * mealToDelete.servings));
                const newFats = Math.max(0, Math.max(0, dayData.fats) - (mealToDelete.recipe.fats * mealToDelete.servings));
                const updatedDay = {
                    ...dayData,
                    calories: newCalories,
                    protein: newProtein,
                    carbs: newCarbs,
                    fats: newFats
                };
                setDayData(updatedDay);
                setEditValues({
                    ...editValues,
                    calories: newCalories,
                    protein: newProtein,
                    carbs: newCarbs,
                    fats: newFats
                });
                await api.put(`/users/${currentUserId}/days/${dayData.id}/macros`, {
                    calories: newCalories, protein: newProtein, carbs: newCarbs, fats: newFats
                });
                showToast("Meal removed", 'success');
            }
        }
        catch (error)
        {
            console.error("Error deleting meal: ", error);
            showToast("Failed to delete meal");
        }
    }

    const formattedDate = currentDate.toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric', year: 'numeric' });

    return (
        <Box sx={{display: 'flex', height: '100vh'}}>
            <LeftPanel></LeftPanel>
            <Box sx={{ flexGrow: 1, p: 2, backgroundColor: '#2e2e2e', color: 'white', overflowY: 'auto' }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #555', pb: 2, mb: 2, flexShrink: 0 }}>
                    <Typography variant="h6" color="secondary">
                        <span style={{ color: 'white', fontWeight: 'bold' }}>Day Overview</span>
                    </Typography>
                    <Box sx={{ display: 'flex', flexDirection:'column', alignItems: 'center', gap: 2 }}>
                        <Box>
                            <IconButton onClick={previousDay} sx={{ color: 'white' }}><ChevronLeftIcon /></IconButton>
                            <Button variant="outlined" startIcon={<CalendarMonthIcon />} onClick={handleCalendarOpen} sx={{ color: 'white', borderColor: '#777', '&:hover': {borderColor: '#aaa'}}}>
                                {formattedDate}
                            </Button>
                            <IconButton onClick={nextDay} sx={{ color: 'white' }}><ChevronRightIcon /></IconButton>
                        </Box>
                    </Box>
                </Box>
                {dayData ? (
                    <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, flex: 1, minHeight: 0}}>
                        <Paper sx={{ p: 2, backgroundColor: '#3e3e3e', color: 'white', width: '100%', flexShrink: 0 }}>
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
                                                            value={editValues.calories}
                                                            onChange={(e) => handleInputChange('calories', e.target.value)}
                                                            onBlur={(e) => handleUpdateStat('calories', e.target.value)}
                                                            onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                            sx={customInputStyle}
                                                        />
                                                    </Box>
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                        <Typography sx={{ width: '60px' }}>Protein:</Typography>
                                                        <TextField
                                                            variant="outlined" size="small"
                                                            value={editValues.protein}
                                                            onChange={(e) => handleInputChange('protein', e.target.value)}
                                                            onBlur={(e) => handleUpdateStat('protein', e.target.value)}
                                                            onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                            sx={customInputStyle}
                                                        />
                                                    </Box>
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                        <Typography sx={{ width: '65px' }} >Carbs:</Typography>
                                                        <TextField
                                                            variant="outlined" size="small"
                                                            value={editValues.carbs}
                                                            onChange={(e) => handleInputChange('carbs', e.target.value)}
                                                            onBlur={(e) => handleUpdateStat('carbs', e.target.value)}
                                                            onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                                            sx={customInputStyle}
                                                        />
                                                    </Box>
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                                        <Typography sx={{ width: '60px' }}>Fats:</Typography>
                                                        <TextField
                                                            variant="outlined" size="small"
                                                            value={editValues.fats}
                                                            onChange={(e) => handleInputChange('fats', e.target.value)}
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
                                                        value={editValues.weight}
                                                        onChange={(e) => handleInputChange('weight', e.target.value)}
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
                                                        value={editValues.steps}
                                                        onChange={(e) => handleInputChange('steps', e.target.value)}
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
                        <Paper sx={{ p: 2, backgroundColor: '#3e3e3e', color: 'white', minHeight: '300px', flex: 1, display: 'flex', flexDirection: 'column' }}>
                            <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center', borderBottom: '2px solid #555', pb: 0.5, mb: 1 }}>
                                <Typography variant="h6" sx={{ mb: 0 }}>Tasks</Typography>
                                <IconButton onClick={() => { closeTaskModal(); setOpenTaskModal(true); }} sx={{ color: "white", ml: "auto", p: 0.5 }}>
                                    <AddIcon />
                                </IconButton>
                            </Box>
                            <Box sx={{ flexGrow: 1, overflowY: 'auto', pr: 1 }}>
                                {tasks && tasks.length > 0 ? (
                                    tasks
                                        .sort((a, b) => a.startTime.localeCompare(b.startTime))
                                        .map((task, index) => (
                                            <Box key={task.id || index}>
                                                <Box sx={{
                                                    display: 'flex', py: 0.5, px: 1, alignItems: 'center',
                                                    '&:hover': { backgroundColor: '#4a4a4a', cursor: 'pointer', '& .action-btn': { opacity: 1, pointerEvents: 'auto' } },
                                                    borderRadius: 1
                                                }}>
                                                    <Typography sx={{ width: '105px', color: '#90caf9', fontWeight: 'bold', flexShrink: 0, fontSize: '0.9rem'}}>
                                                        {task.startTime.substring(0, 5)} - {task.endTime.substring(0, 5)}
                                                    </Typography>
                                                    <Typography sx={{ color: '#e0e0e0', wordBreak: 'break-word', fontSize: '0.9rem'}}>
                                                        {task.description}
                                                    </Typography>
                                                    <Box sx={{ display: 'flex', ml: 'auto', gap: 0.5 }}>
                                                        <IconButton
                                                            className="action-btn"
                                                            size="small"
                                                            onClick={(e) => { e.stopPropagation(); openEditModal(task); }}
                                                            sx={{ color: '#90caf9', opacity: 0, pointerEvents: 'none', transition: 'opacity 0.2s ease-in-out', p: 0.5 }}
                                                        >
                                                            <EditIcon fontSize="small" />
                                                        </IconButton>
                                                        <IconButton
                                                            className="action-btn"
                                                            size="small"
                                                            onClick={(e) => { e.stopPropagation(); deleteTask(task.id); }}
                                                            sx={{ color: '#f44336', opacity: 0, pointerEvents: 'none', transition: 'opacity 0.2s ease-in-out', p: 0.5 }}
                                                        >
                                                            <DeleteIcon fontSize="small" />
                                                        </IconButton>
                                                    </Box>
                                                </Box>
                                                <Divider sx={{ bgcolor: '#555' }} />
                                            </Box>
                                        ))
                                ) : (
                                    <Typography sx={{ color: 'gray', fontStyle: 'italic', mt: 2, textAlign: 'center' }}>
                                        No tasks set for the day!
                                    </Typography>
                                )}
                            </Box>
                        </Paper>
                        <Paper sx={{ p: 2, backgroundColor: '#3e3e3e', color: 'white', minHeight: '300px', flex: 1, display: 'flex', flexDirection: 'column' }}>
                            <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center', borderBottom: '2px solid #555', pb: 0.5, mb: 1 }}>
                                <Typography variant="h6" sx={{ mb: 0 }}>Meals</Typography>
                                <IconButton onClick={() => setOpenMealModal(true)} sx={{ color: "white", ml: "auto", p: 0.5 }}>
                                    <AddIcon />
                                </IconButton>
                            </Box>
                            <Box sx={{ flexGrow: 1, overflowY: 'auto', pr: 1 }}>
                                {meals && meals.length > 0 ? (
                                    meals.map((meal, index) => (
                                        <Box key={meal.id || index}>
                                            <Box sx={{
                                                display: 'flex', py: 0.5, px: 1, alignItems: 'center',
                                                '&:hover': { backgroundColor: '#4a4a4a', cursor: 'pointer', '& .delete-meal-btn': { opacity: 1, pointerEvents: 'auto' } },
                                                borderRadius: 1
                                            }}>
                                                <Typography sx={{ width: '250px', color: '#90caf9', fontWeight: 'bold', flexShrink: 0, fontSize: '0.9rem'}}>
                                                    {meal.recipe.title}
                                                </Typography>
                                                <Typography sx={{ color: '#e0e0e0', fontSize: '0.9rem'}}>
                                                    {meal.servings} serving(s)
                                                </Typography>
                                                <Typography sx={{ color: '#bbb', fontSize: '0.85rem', flexGrow: 1, ml: 3}}>
                                                    {meal.recipe.calories * meal.servings} kcal | P: {meal.recipe.protein * meal.servings}g | C: {meal.recipe.carbs * meal.servings}g | F: {meal.recipe.fats * meal.servings}g
                                                </Typography>
                                                <IconButton
                                                    className="delete-meal-btn"
                                                    size="small"
                                                    onClick={(e) => { e.stopPropagation(); deleteMeal(meal.id); }}
                                                    sx={{ color: '#f44336', opacity: 0, pointerEvents: 'none', transition: 'opacity 0.2s', p: 0.5, ml: 'auto' }}
                                                >
                                                    <DeleteIcon fontSize="small" />
                                                </IconButton>
                                            </Box>
                                            <Divider sx={{ bgcolor: '#555' }} />
                                        </Box>
                                    ))
                                ) : (
                                    <Typography sx={{ color: 'gray', fontStyle: 'italic', mt: 2, textAlign: 'center' }}>
                                        No meals saved for today!
                                    </Typography>
                                )}
                            </Box>
                        </Paper>
                        <Paper sx={{ p: 2, backgroundColor: '#3e3e3e', color: 'white', flexShrink: 0}}>
                            <Typography variant="h6" gutterBottom sx={{ fontSize: '1.1rem', mb: 1 }}>Notes</Typography>
                            <TextField
                                fullWidth multiline variant="outlined" rows={4}
                                value={editValues.notes}
                                onChange={(e) => handleInputChange('notes', e.target.value)}
                                onBlur={(e) => handleUpdateNotes(e.target.value)}
                                onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                sx={{ backgroundColor: '#4a4a4a', borderRadius: 1, textarea: { color: 'white' } }}
                            />
                        </Paper>
                    </Box>
                ) : (
                    <Typography>Loading day data...</Typography>
                )}
            </Box>

            <Popover
                open={Boolean(anchorEl)}
                anchorEl={anchorEl}
                onClose={handleCalendarClose}
                anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}
                transformOrigin={{ vertical: 'top', horizontal: 'center' }}
                sx={{ mt: 1 }}
                slotProps={{
                    paper: {
                        sx: {
                            backgroundColor: '#2e2e2e',
                            color: 'white',
                            border: '1px solid #555',
                            borderRadius: 2,
                            boxShadow: '0px 4px 20px rgba(0, 0, 0, 0.5)'
                        }
                    }
                }}
            >
                <ThemeProvider theme={darkTheme}>
                    <LocalizationProvider dateAdapter={AdapterDayjs}>
                        <DateCalendar
                            value={dayjs(currentDate)}
                            onChange={handleDateChange}
                        />
                    </LocalizationProvider>
                </ThemeProvider>
            </Popover>

            <Dialog
                open={openTaskModal}
                onClose={() => setOpenTaskModal(false)}
                slotProps={{
                    backdrop: {
                        sx: { backdropFilter: 'blur(5px)', backgroundColor: 'rgba(0, 0, 0, 0.6)' }
                    },
                    paper: {
                        sx: { backgroundColor: '#3e3e3e', color: 'white', minWidth: '400px' }
                    }
                }}
            >
                <DialogTitle>Add New Task</DialogTitle>
                <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 3 }}>
                    <Box sx={{ display: 'flex', gap: 2, mt: 1 }}>
                        <TextField
                            label="Start Time" type="time" fullWidth variant="outlined"
                            slotProps={{
                                inputLabel: { shrink: true },
                                htmlInput: { lang: 'en-GB' }
                            }}
                            value={taskStart} onChange={(e) => setTaskStart(e.target.value)}
                            sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                        />
                        <TextField
                            label="End Time" type="time" fullWidth variant="outlined"
                            slotProps={{
                                inputLabel: { shrink: true },
                                htmlInput: { lang: 'en-GB' }
                            }}
                            value={taskEnd} onChange={(e) => setTaskEnd(e.target.value)}
                            sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                        />
                    </Box>
                    <TextField
                        label="Description" fullWidth multiline rows={3}
                        value={taskDesc} onChange={(e) => setTaskDesc(e.target.value)}
                        sx={{ textarea: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                    />
                </DialogContent>
                <DialogActions sx={{ p: 2 }}>
                    <Button onClick={() => setOpenTaskModal(false)} sx={{ color: 'gray' }}>
                        Cancel
                    </Button>
                    <Button variant="contained" onClick={saveTask}>
                        {editingTaskId ? "Update" : "Save"}
                    </Button>
                </DialogActions>
            </Dialog>

            <Dialog
                open={openMealModal}
                onClose={() => setOpenMealModal(false)}
                slotProps={{
                    backdrop: { sx: { backdropFilter: 'blur(5px)', backgroundColor: 'rgba(0, 0, 0, 0.6)' } },
                    paper: { sx: { backgroundColor: '#3e3e3e', color: 'white', minWidth: '450px' } }
                }}
            >
                <DialogTitle sx={{ pb: 1 }}>Add Meal</DialogTitle>

                <Tabs
                    value={mealTab}
                    onChange={handleMealTabChange}
                    variant="fullWidth"
                    sx={{ borderBottom: '1px solid #555', '& .MuiTab-root': { color: 'gray' }, '& .Mui-selected': { color: '#90caf9 !important' }, '& .MuiTabs-indicator': { backgroundColor: '#90caf9' } }}
                >
                    <Tab label="Recipes" />
                    <Tab label="Quick Recipes" />
                    <Tab label="New Quick" />
                </Tabs>

                <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 3, pt: 3 }}>

                    {(mealTab === 0 || mealTab === 1) && (
                        <>
                            <FormControl fullWidth>
                                <InputLabel id="recipe-select-label" sx={{ color: 'gray' }}>Select Item</InputLabel>
                                <Select
                                    labelId="recipe-select-label"
                                    value={selectedRecipeId}
                                    label="Select Item"
                                    onChange={(e) => setSelectedRecipeId(Number(e.target.value))}
                                    sx={{ color: 'white', '.MuiOutlinedInput-notchedOutline': { borderColor: '#777' }, '& .MuiSvgIcon-root': { color: 'white' } }}
                                    MenuProps={{ sx: { '& .MuiPaper-root': { bgcolor: '#3e3e3e', color: 'white' } } }}
                                >
                                    {(mealTab === 0 ? savedRecipes : quickRecipes).map(r => (
                                        <MenuItem key={r.id} value={r.id}>{r.title}</MenuItem>
                                    ))}
                                </Select>
                            </FormControl>

                            <TextField
                                label="Servings" type="number" fullWidth
                                value={mealServings} onChange={(e) => setMealServings(parseFloat(e.target.value))}
                                sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                            />
                        </>
                    )}

                    {mealTab === 2 && (
                        <>
                            <TextField
                                label="Item Name" fullWidth
                                value={newQuickTitle} onChange={(e) => setNewQuickTitle(e.target.value)}
                                sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                            />
                            <Box sx={{display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2}}>
                                <TextField
                                    label="Calories" type="number" size="small"
                                    value={newQuickCalories} onChange={(e) => setNewQuickCalories(parseInt(e.target.value))}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Protein (g)" type="number" size="small"
                                    value={newQuickProtein} onChange={(e) => setNewQuickProtein(parseInt(e.target.value))}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Carbs (g)" type="number" size="small"
                                    value={newQuickCarbs} onChange={(e) => setNewQuickCarbs(parseInt(e.target.value))}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Fats (g)" type="number" size="small"
                                    value={newQuickFats} onChange={(e) => setNewQuickFats(parseInt(e.target.value))}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                            </Box>
                        </>
                    )}
                </DialogContent>
                <DialogActions sx={{ p: 2 }}>
                    <Button onClick={() => setOpenMealModal(false)} sx={{ color: 'gray' }}>Cancel</Button>
                    <Button variant="contained" onClick={addMeal} disabled={mealTab !== 2 && !selectedRecipeId}>
                        Add Meal
                    </Button>
                </DialogActions>
            </Dialog>
            <Snackbar
                open={toast.open}
                autoHideDuration={4000}
                onClose={handleCloseToast}
                anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
            >
                <Alert onClose={handleCloseToast} severity={toast.severity} sx={{ width: '100%' }}>
                    {toast.message}
                </Alert>
            </Snackbar>
        </Box>
    )
}