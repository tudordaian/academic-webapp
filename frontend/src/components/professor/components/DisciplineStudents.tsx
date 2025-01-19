import React from 'react';
import Student from '../../student/types/Student.ts';

interface DisciplineStudentsProps {
    students: Student[];
    selectedDisciplineName: string;
}

const DisciplineStudents: React.FC<DisciplineStudentsProps> = ({ students, selectedDisciplineName }) => {
    return (
        <>
            {students.length > 0 && (
                <div>
                    <h2>{selectedDisciplineName} students</h2>
                    <ul>
                        {students.map((student, index) => (
                            <li key={index}>
                                <p>Username: {student.email}</p>
                                <p>First Name: {student.firstName}</p>
                                <p>Last Name: {student.lastName}</p>
                                <p>Academic Degree: {student.academicDegree}</p>
                                <p>Study Year: {student.studyYear}</p>
                                <p>Group: {student.group}</p>
                            </li>
                        ))}
                    </ul>
                </div>
            )}
        </>
    );
};

export default DisciplineStudents;