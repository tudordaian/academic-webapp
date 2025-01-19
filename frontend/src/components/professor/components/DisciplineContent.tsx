// src/components/professor/components/DisciplineContent.tsx
import React from 'react';
import EvaluationForm from './EvaluationForm.tsx';

interface DisciplineContentProps {
    disciplineContent: any;
    handleSaveEvaluations: (updatedEvaluations: { [key: string]: number }) => void;
    handleUploadFile: (event: React.ChangeEvent<HTMLInputElement>, resourceType: 'course' | 'lab') => void;
    handleDownloadFile: (fileUrl: string) => void;
    handleDeleteFile: (deleteUrl: string) => void;
}

const DisciplineContent: React.FC<DisciplineContentProps> = ({
                                                                 disciplineContent,
                                                                 handleSaveEvaluations,
                                                                 handleUploadFile,
                                                                 handleDownloadFile,
                                                                 handleDeleteFile
                                                             }) => {
    return (
        <div>
            <h3>Discipline evaluations</h3>
            <EvaluationForm evaluations={disciplineContent.evaluations} onSave={handleSaveEvaluations} />
            <h2>Discipline Content</h2>
            <h3>Course Resources</h3>
            <input type="file" multiple onChange={(e) => handleUploadFile(e, 'course')} />
            <table>
                <thead>
                <tr>
                    <th>Title</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                {disciplineContent.course_resources && disciplineContent.course_resources.map((resource: { title: string; file: string; deleteFileUrl: string }, index: number) => (
                    <tr key={index}>
                        <td>{resource.title}</td>
                        <td>
                            <button onClick={() => handleDownloadFile(resource.file)}>Download</button>
                            <button onClick={() => handleDeleteFile(resource.deleteFileUrl)}>Delete</button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
            <h3>Lab Resources</h3>
            <input type="file" multiple onChange={(e) => handleUploadFile(e, 'lab')} />
            <table>
                <thead>
                <tr>
                    <th>Title</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                {disciplineContent.lab_resources && disciplineContent.lab_resources.map((resource: { title: string; file: string; deleteFileUrl: string }, index: number) => (
                    <tr key={index}>
                        <td>{resource.title}</td>
                        <td>
                            <button onClick={() => handleDownloadFile(resource.file)}>Download</button>
                            <button onClick={() => handleDeleteFile(resource.deleteFileUrl)}>Delete</button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
};

export default DisciplineContent;