import { useCallback } from 'react';

const useDeleteFile = (token: string, handleShowDisciplineContent: (href: string) => Promise<void>, disciplineContent: any) => {
    const handleDeleteFile = useCallback(async (deleteUrl: string) => {
        const response = await fetch(deleteUrl, {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        if (response.ok) {
            await handleShowDisciplineContent(disciplineContent._links.self.href);
        } else {
            console.error("Failed to delete file");
        }
    }, [token, handleShowDisciplineContent, disciplineContent]);

    return { handleDeleteFile };
};

export default useDeleteFile;