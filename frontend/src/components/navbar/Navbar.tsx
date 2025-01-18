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
        // creez un obiect TokenRequest si fac un apel grpc catre destroyToken pt a face logout
        const request = TokenRequest.create();
        request.token = token;
        const call = await client.destroyToken(request);
        const response: DestroyResponse = call.response;
        if (response.success) {
            setToken('');
            setSub('');
            setRole('');
            setIsLoggedIn(false);
            // console.log("Token destroyed successfully");
        } else {
            console.error("Failed to destroy token");
        }
    };

    return (
        <nav>
            <h1>Academic platform</h1>
            {isLoggedIn && <button onClick={handleLogout}>Logout</button>}
        </nav>
    );
};

export default Navbar;