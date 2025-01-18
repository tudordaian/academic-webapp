import React from 'react';
import { Navigate } from 'react-router-dom';
import ProtectedRouteProps from "../props/ProtectedRouteProps.ts";



const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ isLoggedIn, role, allowedRoles, children }) => {
    if (!isLoggedIn) {
        return <Navigate to="/" />;
    }

    if (!allowedRoles.includes(role)) {
        return <Navigate to="/" />;
    }

    return <>{children}</>;
};

export default ProtectedRoute;