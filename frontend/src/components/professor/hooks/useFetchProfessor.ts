import { useState, useEffect, useCallback } from "react";
import Professor from "../types/Professor.ts";


const useFetchProfessor = (sub: string, token: string) => {
    const [professor, setProfessor] = useState<Professor | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    const fetchProfessor = useCallback(async () => {
        setLoading(true);
        try {
            const response = await fetch(`http://localhost:8080/api/academicdb/professors/user?username=${sub}`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const data = await response.json();
            setProfessor(data);
        } catch (err) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("unknown error");
            }
        } finally {
            setLoading(false);
        }
    }, [sub, token]);

    useEffect(() => {
        fetchProfessor();
    }, [fetchProfessor]);

    return { professor, loading, error };
};

export default useFetchProfessor;