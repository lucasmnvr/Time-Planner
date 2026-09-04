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
    Typography
} from "@mui/material";
import {useState, useEffect} from "react";
import axios from "axios";
import AddIcon from "@mui/icons-material/Add";
import DeleteIcon from "@mui/icons-material/Delete";

export default function Recipes() {
    const [recipes, setRecipes] = useState<any[]>([]);
    const userString = localStorage.getItem('currentUser');
    const currentUser = userString ? JSON.parse(userString) : null;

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

    useEffect(()=>{
        async function fetchRecipes() {
            if (!currentUser) return;
            try
            {
                const response=await axios.get(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/recipes`);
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
        if (!currentUser) return;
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
            const response=await axios.post(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/recipes`, payload);
            setRecipes([...recipes, response.data]);
            setRecipeTitle(''); setRecipeIngredients(''); setRecipePreparation('');
            setRecipeCalories(0); setRecipeProtein(0); setRecipeCarbs(0); setRecipeFats(0);
            setOpenRecipeModal(false);
        }
        catch (error)
        {
            console.error("Error when adding new recipe: ", error);
        }
    }

    async function deleteRecipe(recipeId: number, e: React.MouseEvent) {
        e.stopPropagation();
        if (!currentUser) return;
        try {
            await axios.delete(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/recipes/${recipeId}`);
            setRecipes(recipes.filter(r => r.id !== recipeId));
        }
        catch (error)
        {
            console.error("Error deleting recipe: ", error);
        }
    }

    const openRecipeDetails = (recipe: any) => {
        setSelectedRecipe(recipe);
        setOpenDetailsModal(true);
    };

    const handleUpdateRecipeNumeric = async (statName: string, value: string) => {
        if (!selectedRecipe || !currentUser) return;
        const numericValue = parseInt(value) || 0;
        try
        {
            const response = await axios.put(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/recipes/${selectedRecipe.id}/${statName}?value=${numericValue}`);
            setSelectedRecipe(response.data);
            setRecipes(recipes.map(r => r.id === selectedRecipe.id ? response.data : r));
        }
        catch (error)
        {
            console.error(`Error when updating ${statName}: `, error);
        }
    };

    const handleUpdateRecipeText = async (fieldName: string, textValue: string) => {
        if (!selectedRecipe || !currentUser) return;
        try
        {
            const payload = { [fieldName]: textValue };
            const response = await axios.put(`${import.meta.env.VITE_API_URL}/users/${currentUser.id}/recipes/${selectedRecipe.id}/${fieldName}`, payload);
            setSelectedRecipe(response.data);
            setRecipes(recipes.map(r => r.id === selectedRecipe.id ? response.data : r));
        }
        catch (error)
        {
            console.error(`Error when updating ${fieldName}: `, error);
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
                                onBlur={(e) => handleUpdateRecipeText('title', e.target.value)}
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
                                onBlur={(e) => handleUpdateRecipeText('ingredients', e.target.value)}
                                sx={{ backgroundColor: '#2e2e2e', borderRadius: 1, textarea: { color: 'white' }, fieldset: { borderColor: '#555' } }}
                            />

                            <Typography variant="subtitle1" color="gray" sx={{ mb: -2 }}>Preparation</Typography>
                            <TextField
                                fullWidth multiline rows={4} variant="outlined"
                                key={`prep-${selectedRecipe.preparation}`}
                                defaultValue={selectedRecipe.preparation}
                                onBlur={(e) => handleUpdateRecipeText('preparation', e.target.value)}
                                sx={{ backgroundColor: '#2e2e2e', borderRadius: 1, textarea: { color: 'white' }, fieldset: { borderColor: '#555' } }}
                            />

                            <Typography variant="subtitle1" color="gray" sx={{ mb: -2 }}>Macros & Calories</Typography>
                            <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 2, backgroundColor: '#2e2e2e', p: 2, borderRadius: 1, border: '1px solid #555' }}>
                                <TextField
                                    label="Calories" type="number" variant="outlined" size="small"
                                    key={`cal-${selectedRecipe.calories}`}
                                    defaultValue={selectedRecipe.calories}
                                    onBlur={(e) => handleUpdateRecipeNumeric('calories', e.target.value)}
                                    onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Protein" type="number" variant="outlined" size="small"
                                    key={`pro-${selectedRecipe.protein}`}
                                    defaultValue={selectedRecipe.protein}
                                    onBlur={(e) => handleUpdateRecipeNumeric('protein', e.target.value)}
                                    onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Carbs" type="number" variant="outlined" size="small"
                                    key={`car-${selectedRecipe.carbs}`}
                                    defaultValue={selectedRecipe.carbs}
                                    onBlur={(e) => handleUpdateRecipeNumeric('carbs', e.target.value)}
                                    onKeyDown={(e) => { if (e.key === 'Enter') (e.target as HTMLInputElement).blur(); }}
                                    sx={{ input: { color: 'white' }, label: { color: 'gray' }, fieldset: { borderColor: '#777' } }}
                                />
                                <TextField
                                    label="Fats" type="number" variant="outlined" size="small"
                                    key={`fat-${selectedRecipe.fats}`}
                                    defaultValue={selectedRecipe.fats}
                                    onBlur={(e) => handleUpdateRecipeNumeric('fats', e.target.value)}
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
        </Box>
    );
}