import { BrowserRouter as Router, Route, Routes } from 'react-router-dom';
import './App.css';
import Login from "./components/Login";
import { useState } from 'react';
import ProtectedRoute from './components/ProtectedRoute';
import StudentPage from './components/student/StudentPage';
import ProfessorPage from './components/professor/ProfessorPage';
import AdminPage from './components/admin/AdminPage.tsx';
import Navbar from './components/navbar/Navbar';

function App() {
    const [token, setToken] = useState('');
    const [sub, setSub] = useState('');
    const [role, setRole] = useState('');
    const [isLoggedIn, setIsLoggedIn] = useState(false);

    return (
        <>
            <Router>
                <Navbar
                    isLoggedIn={isLoggedIn}
                    setToken={setToken}
                    setSub={setSub}
                    setRole={setRole}
                    setIsLoggedIn={setIsLoggedIn}
                    token={token}
                />
                <Routes>
                    <Route path="/" element={
                        <div>
                            <Login setToken={setToken} setSub={setSub} setRole={setRole} setIsLoggedIn={setIsLoggedIn} />
                        </div>}
                    />
                    <Route path="/student" element={
                        <ProtectedRoute isLoggedIn={isLoggedIn} sub={sub} role={role} allowedRoles={['student']}>
                            <StudentPage sub={sub} role={role} token={token}/>
                        </ProtectedRoute>
                    } />
                    <Route path="/professor" element={
                        <ProtectedRoute isLoggedIn={isLoggedIn} sub={sub} role={role} allowedRoles={['professor']}>
                            <ProfessorPage sub={sub} role={role} token={token}/>
                        </ProtectedRoute>
                    } />
                    <Route path="/admin" element={
                        <ProtectedRoute isLoggedIn={isLoggedIn} sub={sub} role={role} allowedRoles={['admin']}>
                            <AdminPage sub={sub} role={role} token={token}/>
                        </ProtectedRoute>
                    } />
                </Routes>
            </Router>
        </>
    );
}

export default App;