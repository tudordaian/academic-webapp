import { useState } from 'react';
import ProfessorDiscipline from '../types/ProfessorDiscipline.ts';

const useFetchDisciplines = (professor: any, token: string) => {
    const [disciplines, setDisciplines] = useState<ProfessorDiscipline[]>([]);
    const [selectedComponent, setSelectedComponent] = useState<string>("");

    const handleFetchDisciplines = async () => {
        if (professor) {
            const response = await fetch(professor._links.disciplines.href, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            const data = await response.json();
            setDisciplines(data);
            setSelectedComponent("disciplines");
        }
    };

    return { disciplines, setDisciplines, selectedComponent, setSelectedComponent, handleFetchDisciplines };
};

export default useFetchDisciplines;