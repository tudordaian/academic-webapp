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
                            <li key={index}>
                                <p>Discipline name: {discipline.disciplineName}</p>
                                <p>Code: {discipline.code}</p>
                                <p>Category: {discipline.disciplineCategory}</p>
                                <p>Type: {discipline.disciplineType}</p>
                                <p>Exam Type: {discipline.examType}</p>
                                <button onClick={() => handleShowDisciplineContent(discipline.links[0].href)}>
                                    Show Content
                                </button>
                                <button onClick={() => fetchDisciplineStudents(discipline.links[3].href, discipline.disciplineName)}>
                                    Show Students
                                </button>
                                <button onClick={() => confirmDeleteDiscipline(discipline.links[5].href)}>
                                    Delete Discipline
                                </button>
                            </li>
                        ))}
                    </ul>
                </div>
            )}
        </>
    );
};

export default ProfessorDisciplines;