import React from 'react';
import ProfessorDiscipline from '../types/ProfessorDiscipline.ts';

interface ProfessorDisciplinesProps {
    disciplines: ProfessorDiscipline[];
    handleShowDisciplineContent: (href: string) => void;
    fetchDisciplineStudents: (href: string, disciplineName: string) => void;
    confirmDeleteDiscipline: (url: string) => void;
}

const ProfessorDisciplines: React.FC<ProfessorDisciplinesProps> = ({
                                                                       disciplines,
                                                                       handleShowDisciplineContent,
                                                                       fetchDisciplineStudents,
                                                                       confirmDeleteDiscipline
                                                                   }) => {
    return (
        <>
            {disciplines.length > 0 && (
                <div>
                    <h2>Disciplines</h2>
                    <ul>
                        {disciplines.map((discipline, index) => (
                            <li key={index} style={{ display: 'flex', justifyContent: 'space-between' }}>
                                <div style={{ padding: '20px', border: '1px solid white', display: 'flex', flexDirection: 'column', width: '650px', height: '200px' }}>
                                    <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                        <p style={{ marginRight: '10px' }}>Discipline name: {discipline.disciplineName}</p>
                                        <p style={{ marginRight: '10px' }}>Code: {discipline.code}</p>
                                        <p>Category: {discipline.disciplineCategory}</p>
                                    </div>
                                    <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                        <p style={{ marginRight: '10px' }}>Type: {discipline.disciplineType}</p>
                                        <p>Exam Type: {discipline.examType}</p>
                                    </div>
                                    <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                        <button onClick={() => handleShowDisciplineContent(discipline.links[0].href)}>
                                            Show Content
                                        </button>
                                        <button onClick={() => fetchDisciplineStudents(discipline.links[3].href, discipline.disciplineName)}>
                                            Show Students
                                        </button>
                                        <button onClick={() => confirmDeleteDiscipline(discipline.links[5].href)}>
                                            Delete Discipline
                                        </button>
                                    </div>
                                </div>
                            </li>
                        ))}
                    </ul>
                </div>
            )}
        </>
    );
};

export default ProfessorDisciplines;