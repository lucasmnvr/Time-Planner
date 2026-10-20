import LeftPanel from "./LeftPanel.tsx";
import {
    Box,
    Button, Card, CardContent,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    IconButton,
    TextField,
    Typography,
    Snackbar, Alert
} from "@mui/material";
import {useState, useEffect} from "react";
import api from "../api/axios";
import AddIcon from "@mui/icons-material/Add";
import DeleteIcon from "@mui/icons-material/Delete";

export default function Recipes() {
    const [recipes, setRecipes] = useState<any[]>([]);
    const currentUserId = localStorage.getItem('currentUserId');

    const [initialValue, setInitialValue] = useState<string>('');
    const [openRecipeModal, setOpenRecipeModal] = useState(false);
    const [recipeTitle, setRecipeTitle] = useState('');
    const [recipeIngredients, setRecipeIngredients] = useState('');
    const [recipePreparation, setRecipePreparation] = useState('');
    const [recipeCalories, setRecipeCalories] = useState(0);
    const [recipeProtein, setRecipeProtein] = useState(0);
    const [recipeCarbs, setRecipeCarbs] = useState(0);
    const [recipeFats, setRecipeFats] = useState(0);

    const [selectedRecipe, setSelectedRecipe] = useState<any>(null);
    const [openDetailsModal, setOpenDetailsModal] = useState(false);

    const [toast, setToast] = useState<{ open: boolean; message: string; severity: 'error' | 'success' }>({
        open: false, message: '', severity: 'success'
    });

    const handleCloseToast = (_event?: React.SyntheticEvent | Event, reason?: string) => {
        if (reason === 'clickaway') {
            return;
        }
        setToast((prev) => ({ ...prev, open: false }));
    };

    const showToast = (message: string, severity: 'error' | 'success' = 'error') => {
        setToast({ open: true, message, severity });
    };

    useEffect(()=>{
        async function fetchRecipes() {
            if (!currentUserId) return;
            try
            {
                const response=await api.get(`/users/${currentUserId}/recipes`);
                setRecipes(response.data);
            }
            catch (error)
            {
                console.error("Error when retrieving recipes: ", error);
            }
        }
        fetchRecipes();
    }, []);

    async function saveRecipe() {
        if (!currentUserId) return;
        if (!recipeTitle.trim() || !recipeIngredients.trim() || !recipePreparation.trim()) {
            showToast("Title, ingredients, and preparation cannot be empty!");
            return;
        }
        if (recipeCalories < 0 || recipeProtein < 0 || recipeCarbs < 0 || recipeFats < 0) {
            showToast("Nutritional values cannot be negative!");
            return;
        }
        try
        {
            const payload = {
                title: recipeTitle,
                ingredients: recipeIngredients,
                preparation: recipePreparation,
                calories: recipeCalories,
                protein: recipeProtein,
                carbs: recipeCarbs,
                fats: recipeFats,
                is_recipe: true
            }
            const response=await api.post(`/users/${currentUserId}/recipes`, payload);
            setRecipes([...recipes, response.data]);
            setRecipeTitle(''); setRecipeIngredients(''); setRecipePreparation('');
            setRecipeCalories(0); setRecipeProtein(0); setRecipeCarbs(0); setRecipeFats(0);
            setOpenRecipeModal(false);
            showToast("Recipe added successfully", 'success');
        }
        catch (error: any)
        {
            console.error("Error when adding new recipe: ", error);
            const errorMsg = error.response?.data || "Failed to add recipe";
            showToast(typeof errorMsg === 'string' ? errorMsg : "Invalid request");
        }
    }

    async function deleteRecipe(recipeId: number, e: React.MouseEvent) {
        e.stopPropagation();
        if (!currentUserId) return;
        try {
            await api.delete(`/users/${currentUserId}/recipes/${recipeId}`);
            setRecipes(recipes.filter(r => r.id !== recipeId));
            showToast("Recipe deleted", 'success');
        }
        catch (error)
        {
            console.error("Error deleting recipe: ", error);
            showToast("Failed to delete recipe");
        }
    }

    const openRecipeDetails = (recipe: any) => {
        setSelectedRecipe(recipe);
        setOpenDetailsModal(true);
    };

    const handleUpdateRecipeNumeric = async (statName: string, value: string) => {
        if (!selectedRecipe || !currentUserId) return;
        const numericValue = parseInt(value,10);
        if (isNaN(numericValue) || numericValue < 0) {
            showToast(`${statName} must be a valid non-negative number`);
            return;
        }
        try
        {
            const response = await api.put(`/users/${currentUserId}/recipes/${selectedRecipe.id}/${statName}?value=${numericValue}`);
            setSelectedRecipe(response.data);
            setRecipes(recipes.map(r => r.id === selectedRecipe.id ? response.data : r));
            showToast(`${statName} updated`, 'success');
        }
        catch (error: any)
        {
            console.error(`Error when updating ${statName}: `, error);
            const errorMsg = error.response?.data || `Failed to update ${statName}`;
            showToast(typeof errorMsg === 'string' ? errorMsg : "Invalid request");
        }
    };

    const handleUpdateRecipeText = async (fieldName: string, textValue: string) => {
        if (!selectedRecipe || !currentUserId) return;
        if (!textValue.trim()) {
            showToast(`${fieldName} cannot be empty!`);
            return;
        }
        try
        {
            const payload = { value: textValue };
            const response = await api.put(`/users/${currentUserId}/recipes/${selectedRecipe.id}/${fieldName}`, payload);
            setSelectedRecipe(response.data);
            setRecipes(recipes.map(r => r.id === selectedRecipe.id ? response.data : r));
            showToast(`${fieldName} updated`, 'success');
        }
        catch (error: any)
        {
            console.error(`Error when updating ${fieldName}: `, error);
            const errorMsg = error.response?.data || `Failed to update ${fieldName}`;
            showToast(typeof errorMsg === 'string' ? errorMsg : "Invalid request");
        }
    };

    return (
        <Box sx={{display: 'flex', height: '100vh'}}>
            <LeftPanel></LeftPanel>
            <Box sx={{flexGrow: 1, p: 3, backgroundColor: '#2e2e2e', color: 'white', overflowY: 'auto'}}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #555', pb: 2, mb: 2, flexShrink: 0 }}>
                    <Typography variant="h6" color="secondary">
                        <span style={{ color: 'white', fontWeight: 'bold' }}>Recipes</span>
                    </Typography>
                    <IconButton onClick={() => { setOpenRecipeModal(true); }} sx={{ color: "white", ml: "auto", p: 0.5 }}>
                        <AddIcon />
                    </IconButton>
                </Box>
                <Box sx={{ flexGrow: 1, overflowY: 'auto', pr: 1 }}>
                    {recipes && recipes.length > 0 ? (
                        <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(400px, 400px))', gap: 3, ml: 2 }}>
                            {recipes.map((recipe, index) => (
                                <Card
                                    key={recipe.id || index}
                                    onClick={() => openRecipeDetails(recipe)}
                                    sx={{
                                        backgroundColor: '#3e3e3e',
                                        color: 'white',
                                        cursor: 'pointer',
                                        transition: 'transform 0.2s, box-shadow 0.2s',
                                        '&:hover': {
                                            transform: 'scale(1.03)',
                                            boxShadow: '0px 4px 15px rgba(0, 0, 0, 0.4)',
                                            '& .delete-btn': { opacity: 1, pointerEvents: 'auto' }
                                        }
                                    }}
                                >
                                    <CardContent sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', pb: "16px !important" }}>
                                        <Typography variant="h6" sx={{ fontWeight: 'bold', color: '#90caf9', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                                            {recipe.title}
                                        </Typography>
                                        <IconButton
                                            className="delete-btn"
                                            onClick={(e) => deleteRecipe(recipe.id, e)}
                                            size="small"
                                            sx={{ color: '#f44336', opacity: 0, pointerEvents: 'none', transition: 'opacity 0.2s' }}
                                        >
                                            <DeleteIcon />
                                        </IconButton>
                                    </CardContent>
                                </Card>
                            ))}
                        </Box>
                    ) : (
                        <Typography sx={{ color: 'gray', fontStyle: 'italic', mt: 4, textAlign: 'center' }}>No recipes added yet! Click the '+' to start.</Typography>
                    )}
                </Box>
            </Box>

            <Dialog
                open={openRecipeModal}
                onClose={()=>{setOpenRecipeModal(false)}}
                slotProps={{
                    backdrop: {
                        sx: { backdropFilter: 'blur(5px)', backgroundColor: 'rgba(0, 0, 0, 0.6)' }
                    },
                    paper: {
                        sx: { backgroundColor: '#3e3e3e', color: 'white', minWidth: '400px' }
                    }
                }}
            >
                <DialogTitle>Add New Recipe</DialogTitle>
                <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 3 }}>
                    <TextField
                        label="Title" fullWidth multiline rows={1}
                        value={recipeTitle} onChange={(e) => setRecipeTitle(e.target.value)}
                        sx={{ textarea: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' }, mt: 1 }}
                    />
                    <TextField
                        label="Ingredients" fullWidth multiline rows={2}
                        value={recipeIngredients} onChange={(e) => setRecipeIngredients(e.target.value)}
                        sx={{ textarea: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                    />
                    <TextField
                        label="Preparation" fullWidth multiline rows={2}
                        value={recipePreparation} onChange={(e) => setRecipePreparation(e.target.value)}
                        sx={{ textarea: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                    />
                    <Box sx={{display: 'grid', gap: 2}}>
                        <TextField
                            label="Calories" rows={1} variant="outlined" size="small" type="number"
                            value={recipeCalories} onChange={(e) => setRecipeCalories(parseInt(e.target.value))}
                            sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' }, mt: 1 }}
                        />
                        <TextField
                            label="Protein" rows={1} variant="outlined" size="small" type="number"
                            value={recipeProtein} onChange={(e) => setRecipeProtein(parseInt(e.target.value))}
                            sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' }, mt: 1 }}
                        />
                        <TextField
                            label="Carbs" rows={1} variant="outlined" size="small" type="number"
                            value={recipeCarbs} onChange={(e) => setRecipeCarbs(parseInt(e.target.value))}
                            sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' }, mt: 1 }}
                        />
                        <TextField
                            label="Fats" rows={1} variant="outlined" size="small" type="number"
                            value={recipeFats} onChange={(e) => setRecipeFats(parseInt(e.target.value))}
                            sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' }, mt: 1 }}
                        />
                    </Box>
                </DialogContent>
                <DialogActions sx={{ p: 2 }}>
                    <Button onClick={() => setOpenRecipeModal(false)} sx={{ color: 'gray' }}>
                        Cancel
                    </Button>
                    <Button variant="contained" onClick={saveRecipe}>
                        Save
                    </Button>
                </DialogActions>
            </Dialog>

            <Dialog
                open={openDetailsModal}
                onClose={() => setOpenDetailsModal(false)}
                maxWidth="md"
                fullWidth
                slotProps={{
                    backdrop: { sx: { backdropFilter: 'blur(5px)', backgroundColor: 'rgba(0, 0, 0, 0.6)' } },
                    paper: { sx: { backgroundColor: '#3e3e3e', color: 'white' } }
                }}
            >
                {selectedRecipe && (
                    <>
                        <DialogTitle sx={{ borderBottom: '1px solid #555', pb: 2, mb: 2 }}>
                            <TextField
                                fullWidth variant="standard"
                                defaultValue={selectedRecipe.title}
                                onFocus={(e) => setInitialValue(e.target.value)}
                                onBlur={(e) => {
                                    if (e.target.value === initialValue) return;
                                    handleUpdateRecipeText('title', e.target.value);
                                }}
                                onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                sx={{ input: { color: '#90caf9', fontSize: '1.5rem', fontWeight: 'bold' }, '& .MuiInput-underline:before': { borderBottomColor: 'transparent' } }}
                            />
                        </DialogTitle>
                        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 3 }}>

                            <Typography variant="subtitle1" color="gray" sx={{ mb: -2 }}>Ingredients</Typography>
                            <TextField
                                fullWidth multiline rows={4} variant="outlined"
                                key={`ing-${selectedRecipe.ingredients}`}
                                defaultValue={selectedRecipe.ingredients}
                                onFocus={(e) => setInitialValue(e.target.value)}
                                onBlur={(e) => {
                                    if (e.target.value === initialValue) return;
                                    handleUpdateRecipeText('ingredients', e.target.value);
                                }}
                                sx={{ backgroundColor: '#2e2e2e', borderRadius: 1, textarea: { color: 'white' }, fieldset: { borderColor: '#555' } }}
                            />

                            <Typography variant="subtitle1" color="gray" sx={{ mb: -2 }}>Preparation</Typography>
                            <TextField
                                fullWidth multiline rows={4} variant="outlined"
                                key={`prep-${selectedRecipe.preparation}`}
                                defaultValue={selectedRecipe.preparation}
                                onFocus={(e) => setInitialValue(e.target.value)}
                                onBlur={(e) => {
                                    if (e.target.value === initialValue) return;
                                    handleUpdateRecipeText('preparation', e.target.value);
                                }}
                                sx={{ backgroundColor: '#2e2e2e', borderRadius: 1, textarea: { color: 'white' }, fieldset: { borderColor: '#555' } }}
                            />

                            <Typography variant="subtitle1" color="gray" sx={{ mb: -2 }}>Macros & Calories</Typography>
                            <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 2, backgroundColor: '#2e2e2e', p: 2, borderRadius: 1, border: '1px solid #555' }}>
                                <TextField
                                    label="Calories" type="number" variant="outlined" size="small"
                                    key={`cal-${selectedRecipe.calories}`}
                                    defaultValue={selectedRecipe.calories}
                                    onFocus={(e) => setInitialValue(e.target.value)}
                                    onBlur={(e) => {
                                        if (e.target.value === initialValue) return;
                                        handleUpdateRecipeNumeric('calories', e.target.value);
                                    }}
                                    onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Protein" type="number" variant="outlined" size="small"
                                    key={`cal-${selectedRecipe.protein}`}
                                    defaultValue={selectedRecipe.protein}
                                    onFocus={(e) => setInitialValue(e.target.value)}
                                    onBlur={(e) => {
                                        if (e.target.value === initialValue) return;
                                        handleUpdateRecipeNumeric('protein', e.target.value);
                                    }}
                                    onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Carbs" type="number" variant="outlined" size="small"
                                    key={`cal-${selectedRecipe.carbs}`}
                                    defaultValue={selectedRecipe.carbs}
                                    onFocus={(e) => setInitialValue(e.target.value)}
                                    onBlur={(e) => {
                                        if (e.target.value === initialValue) return;
                                        handleUpdateRecipeNumeric('carbs', e.target.value);
                                    }}
                                    onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Fats" type="number" variant="outlined" size="small"
                                    key={`cal-${selectedRecipe.fats}`}
                                    defaultValue={selectedRecipe.fats}
                                    onFocus={(e) => setInitialValue(e.target.value)}
                                    onBlur={(e) => {
                                        if (e.target.value === initialValue) return;
                                        handleUpdateRecipeNumeric('fats', e.target.value);
                                    }}
                                    onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                            </Box>
                        </DialogContent>
                        <DialogActions sx={{ p: 2 }}>
                            <Button onClick={() => setOpenDetailsModal(false)} variant="contained">Close</Button>
                        </DialogActions>
                    </>
                )}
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
    );
}