import LeftPanel from "./LeftPanel.tsx";
import {Box} from "@mui/material";

export default function Recipes() {
    return (
        <Box sx={{display: 'flex', height: '100vh'}}>
            <LeftPanel></LeftPanel>
        </Box>
    );
}