import React from "react";

interface ProtectedRouteProps {
    isLoggedIn: boolean;
    sub: string
    role: string;
    allowedRoles: string[];
    children: React.ReactNode;
}

export default ProtectedRouteProps;