import React from 'react';
import Student from '../types/Student.ts';

interface ShowStudentsProps {
    students: Student[];
    handleDeleteStudent: (url: string) => void;
}

const ShowStudents: React.FC<ShowStudentsProps> = ({ students, handleDeleteStudent }) => {
    return (
        <ul>
            <h2>Students</h2>
            {students && students.length > 0 ? (
                students.map((student) => (
                    <li key={student.id}>
                        <p>First name: {student.firstName}</p>
                        <p>Last name: {student.lastName}</p>
                        <p>Email: {student.email}</p>
                        <p>Academic Degree: {student.academicDegree}</p>
                        <p>Study Year: {student.studyYear}</p>
                        <p>Group: {student.group}</p>
                        <button onClick={() => handleDeleteStudent(student.links[5].href)}>Delete Student</button>
                    </li>
                ))
            ) : (
                <p>No students available.</p>
            )}
        </ul>
    );
};

export default ShowStudents;