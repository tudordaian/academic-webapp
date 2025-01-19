import { useCallback } from 'react';

interface Discipline {
    code: string;
    disciplineOwnerId: number;
    disciplineName: string;
    studyYear: number;
    disciplineType: string;
    disciplineCategory: string;
    examType: string;
}

const useUpsertDiscipline = (professor: any, token: string, handleFetchDisciplines: () => Promise<void>) => {
    const handleUpsertDiscipline = useCallback(async (discipline: Discipline) => {
        if (!professor) return;

        const response = await fetch(professor._links.upsert_discipline.href, {
            method: professor._links.upsert_discipline.type,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(discipline)
        });

        if (response.ok) {
            await handleFetchDisciplines();
        } else {
            console.error("Failed to upsert discipline");
        }
    }, [professor, token, handleFetchDisciplines]);

    return { handleUpsertDiscipline };
};

export default useUpsertDiscipline;