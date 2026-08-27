import { Link } from 'react-router-dom';

export default function Home() {
    return (
        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', marginTop: '15vh', fontFamily: 'sans-serif' }}>
            <h1>Time Planner</h1>
            <p>Organize your tasks for any given day in an efficient way!</p>

            <div style={{ display: 'flex', gap: '15px', marginTop: '20px' }}>
                <Link to="/login" style={{ padding: '10px 20px', backgroundColor: '#007BFF', color: 'white', textDecoration: 'none', borderRadius: '5px' }}>
                    Login
                </Link>
                <Link to="/register" style={{ padding: '10px 20px', border: '1px solid #007BFF', color: '#007BFF', textDecoration: 'none', borderRadius: '5px' }}>
                    Register
                </Link>
            </div>
        </div>
    );
}