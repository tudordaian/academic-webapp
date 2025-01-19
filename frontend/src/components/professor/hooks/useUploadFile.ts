import { useCallback } from 'react';

const useUploadFile = (token: string, disciplineContent: any, handleShowDisciplineContent: (href: string) => Promise<void>) => {
    const handleUploadFile = useCallback(async (event: React.ChangeEvent<HTMLInputElement>, resourceType: 'course' | 'lab') => {
        const files = event.target.files;
        if (!files || files.length === 0) return;

        const formData = new FormData();
        const fileNames: string[] = [];

        for (let i = 0; i < files.length; i++) {
            formData.append(`${resourceType}_files`, files[i]);
            const fileNameWithoutExtension = files[i].name.split('.').slice(0, -1).join('.');
            fileNames.push(fileNameWithoutExtension);
        }

        formData.append(`${resourceType}_titles`, JSON.stringify(fileNames));
        const uploadUrl = disciplineContent._links['upload-file'].href;
        const response = await fetch(uploadUrl, {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${token}`
            },
            body: formData
        });
        if (response.ok) {
            await handleShowDisciplineContent(disciplineContent._links.self.href);
        } else {
            console.error("Failed to upload files");
        }
    }, [token, disciplineContent, handleShowDisciplineContent]);

    return { handleUploadFile };
};

export default useUploadFile;