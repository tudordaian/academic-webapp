import { useCallback } from 'react';

const useDownloadFile = (token: string) => {
    const handleDownloadFile = useCallback(async (fileUrl: string) => {
        const response = await fetch(fileUrl, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileUrl.split('?filename=')[1];
        document.body.appendChild(a);
        a.click();
    }, [token]);

    return { handleDownloadFile };
};

export default useDownloadFile;