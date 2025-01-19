import React from 'react';
import Student from '../../student/types/Student.ts';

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
                    <li key={student.id} style={{ display: 'flex', justifyContent: 'space-between' }}>
                        <div style={{ border: '1px solid white', display: 'flex', flexDirection: 'column', width: '650px', height: '200px' }}>
                            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                <p style={{ marginRight: '10px' }}>First name: {student.firstName}</p>
                                <p style={{ marginRight: '10px' }}>Last name: {student.lastName}</p>
                                <p>Email: {student.email}</p>
                            </div>
                            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                <p style={{ marginRight: '10px' }}>Academic Degree: {student.academicDegree}</p>
                                <p style={{ marginRight: '10px' }}>Study Year: {student.studyYear}</p>
                                <p>Group: {student.group}</p>
                            </div>
                            <button onClick={() => handleDeleteStudent(student.links[5].href)}>Delete Student</button>
                        </div>
                    </li>
                ))
            ) : (
                <p>No students available.</p>
            )}
        </ul>
    );
};

export default ShowStudents;