import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import client from '../grpc/grpcClient';
import { AuthRequest, AuthResponse, TokenRequest, TokenResponse } from "../idm_service";

interface LoginProps {
    setToken: (token: string) => void;
    setSub: (sub: string) => void;
    setRole: (role: string) => void;
    setIsLoggedIn: (isLoggedIn: boolean) => void;
}

const Login: React.FC<LoginProps> = ({ setToken, setSub, setRole, setIsLoggedIn }) => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [message, setMessage] = useState('');
    const navigate = useNavigate();

    const handleLogin = async () => {
        // Creez un obiect AuthRequest
        const request = AuthRequest.create();
        request.email = email;
        request.password = password;

        // Apel grpc catre metoda de autentificare
        const call = await client.authenticate(request);
        const response: AuthResponse = call.response;
        const receivedToken = response.token;
        if (receivedToken === "invalid credentials") {
            setMessage("Invalid credentials");
            return;
        }
        setToken(receivedToken);

        // Apel grpc catre metoda de validare token
        const tokenRequest = TokenRequest.create();
        tokenRequest.token = receivedToken;
        const tokenCall = await client.validateToken(tokenRequest);
        const tokenResponse: TokenResponse = tokenCall.response;
        if (!tokenResponse.valid) {
            setMessage("Invalid token");
            return;
        }
        if (tokenResponse.expired) {
            setMessage("Token expired");
            return;
        }

        // Setez sub si role in state si redirectionez unde trebuie
        setSub(tokenResponse.sub);
        setRole(tokenResponse.role);
        console.log("Sub: " + tokenResponse.sub);
        console.log("Role: " + tokenResponse.role);
        setIsLoggedIn(true);
        if (tokenResponse.role === 'student') {
            navigate('/student');
        } else if (tokenResponse.role === 'professor') {
            navigate('/professor');
        } else if (tokenResponse.role === 'admin') {
            navigate('/admin');
        }
    };

    return (
        <div>
            <h2>Login</h2>
            <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="Email"
            />
            <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Password"
            />
            <button onClick={handleLogin}>Login</button>
            {message && <p>{message}</p>}
        </div>
    );
};

export default Login;