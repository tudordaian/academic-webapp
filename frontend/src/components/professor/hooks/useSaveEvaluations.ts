import { useCallback } from 'react';

const useSaveEvaluations = (token: string, disciplineContent: any, handleShowDisciplineContent: (href: string) => Promise<void>) => {
    const handleSaveEvaluations = useCallback(async (updatedEvaluations: { [key: string]: number }) => {
        if (!disciplineContent) return;

        const updateUrl = disciplineContent._links.update.href;
        const response = await fetch(updateUrl, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify({ evaluations: updatedEvaluations })
        });

        if (response.ok) {
            await handleShowDisciplineContent(disciplineContent._links.self.href);
        } else {
            console.error("Failed to update evaluations");
        }
    }, [token, disciplineContent, handleShowDisciplineContent]);

    return { handleSaveEvaluations };
};

export default useSaveEvaluations;