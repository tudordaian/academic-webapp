import { useCallback } from 'react';
import Student from '../../student/types/Student';

const useFetchDisciplineStudents = (token: string,
                                    setSelectedDisciplineName: (name: string) => void,
                                    setStudents: (students: Student[]) => void,
                                    setSelectedComponent: (component: string) => void) => {
    const fetchDisciplineStudents = useCallback(async (href: string, disciplineName: string) => {
        setSelectedDisciplineName(disciplineName);
        const response = await fetch(href, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const data = await response.json();
        setStudents(data);
        setSelectedComponent("students");
    }, [token, setSelectedDisciplineName, setStudents, setSelectedComponent]);

    return { fetchDisciplineStudents };
};

export default useFetchDisciplineStudents;