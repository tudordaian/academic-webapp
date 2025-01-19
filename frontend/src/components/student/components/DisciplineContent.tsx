import React from "react";

interface DisciplineContentProps {
    disciplineContent: any;
    handleDownloadFile: (fileUrl: string) => void;
}

const DisciplineContent: React.FC<DisciplineContentProps> = ({ disciplineContent, handleDownloadFile }) => {
    return (
        <div style={{ marginTop: '20px', border: '1px solid white', display: 'flex', flexDirection: 'column', width: '650px', padding: '10px' }}>
            <h2>Discipline Content</h2>
            <h3>Course Resources</h3>
            <table>
                <thead>
                <tr>
                    <th>Title</th>
                </tr>
                </thead>
                <tbody>
                {disciplineContent.course_resources.map((resource: any, index: number) => (
                    <tr key={index}>
                        <td>{resource.title}</td>
                        <td>
                            <button onClick={() => handleDownloadFile(resource.file)}>
                                Download
                            </button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
            <h3>Lab Resources</h3>
            <table>
                <thead>
                <tr>
                    <th>Title</th>
                </tr>
                </thead>
                <tbody>
                {disciplineContent.lab_resources.map((resource: any, index: number) => (
                    <tr key={index}>
                        <td>{resource.title}</td>
                        <td>
                            <button onClick={() => handleDownloadFile(resource.file)}>
                                Download
                            </button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
};

export default DisciplineContent;