import React from 'react';
import client from '../../grpc/grpcClient';
import { TokenRequest, DestroyResponse } from "../../idm_service";

interface NavbarProps {
    isLoggedIn: boolean;
    setToken: (token: string) => void;
    setSub: (sub: string) => void;
    setRole: (role: string) => void;
    setIsLoggedIn: (isLoggedIn: boolean) => void;
    token: string;
}

const Navbar: React.FC<NavbarProps> = ({ isLoggedIn, setToken, setSub, setRole, setIsLoggedIn, token }) => {

    const handleLogout = async () => {
        const request = TokenRequest.create();
        request.token = token;
        const call = await client.destroyToken(request);
        const response: DestroyResponse = call.response;
        if (response.success) {
            setToken('');
            setSub('');
            setRole('');
            setIsLoggedIn(false);
        } else {
            console.error("Failed to destroy token");
        }
    };

    const openLink = async (url: string) => {
        if (token) {
            try {
                const response = await fetch(url, {
                    method: 'GET',
                    headers: {
                        'Authorization': `Bearer ${token}`
                    }
                });
                if (response.ok) {
                    const newWindow = window.open();
                    if (newWindow) {
                        newWindow.document.write(await response.text());
                    }
                } else {
                    console.error("Failed to open link", response.statusText);
                }
            } catch (error) {
                console.error("Error opening link", error);
            }
        } else {
            console.error("No token provided");
        }
    };

    return (
        <nav style={{ backgroundColor: 'darkgray', padding: '10px', borderRadius: '5px' }}>
            <h1>Academic platform</h1>
            {isLoggedIn && (
                <>
                    <button style={{ marginLeft: '10px' }} onClick={() => openLink('http://localhost:8080/v3/api-docs')}>API Docs 8080</button>
                    <button style={{ marginLeft: '10px' }} onClick={() => openLink('http://localhost:8081/v3/api-docs')}>API Docs 8081</button>
                    <button style={{ marginLeft: '10px' }} onClick={handleLogout}>Logout</button>
                </>
            )}
        </nav>
    );
};

export default Navbar;