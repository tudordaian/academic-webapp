import {useState, useEffect, useCallback} from "react";
import Student from "../types/Student.ts";


const useFetchStudent = (sub: string, token: string) => {
    const [student, setStudent] = useState<Student | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    const fetchStudent = useCallback(async () => {
        setLoading(true);
        try {
            const response = await fetch(`http://localhost:8080/api/academicdb/students/user?username=${sub}`, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const data = await response.json();
            setStudent(data);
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
        fetchStudent();
    }, [fetchStudent]);

    return { student, loading, error, fetchStudent };
};


export default useFetchStudent;