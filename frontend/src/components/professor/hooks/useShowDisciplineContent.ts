import { useCallback } from 'react';

const useShowDisciplineContent = (token: string, setDisciplineContent: (data: any) => void, setSelectedComponent: (component: string) => void) => {
    const handleShowDisciplineContent = useCallback(async (href: string) => {
        const response = await fetch(href, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const data = await response.json();
        setDisciplineContent(data);
        setSelectedComponent("disciplineContent");
    }, [token, setDisciplineContent, setSelectedComponent]);

    return { handleShowDisciplineContent };
};

export default useShowDisciplineContent;