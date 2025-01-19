import React from 'react';
import Student from '../../student/types/Student.ts';

interface CreateStudentProps {
    newStudent: Partial<Student>;
    studyYears: number[];
    createError: string | null;
    handleInputChange: (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => void;
    handleCreateStudent: (event: React.FormEvent) => void;
}

const CreateStudent: React.FC<CreateStudentProps> = ({
                                                         newStudent,
                                                         studyYears,
                                                         createError,
                                                         handleInputChange,
                                                         handleCreateStudent
                                                     }) => {
    return (
        <form onSubmit={handleCreateStudent}>
            <input
                type="text"
                name="firstName"
                placeholder="First Name"
                value={newStudent.firstName}
                onChange={handleInputChange}
                required
            />
            <input
                type="text"
                name="lastName"
                placeholder="Last Name"
                value={newStudent.lastName}
                onChange={handleInputChange}
                required
            />
            <input
                type="email"
                name="email"
                placeholder="Email"
                value={newStudent.email}
                onChange={handleInputChange}
                required
            />
            <select
                name="academicDegree"
                value={newStudent.academicDegree}
                onChange={handleInputChange}
                required
            >
                <option value="">Select Academic Degree</option>
                <option value="BACHELOR">BACHELOR</option>
                <option value="MASTER">MASTER</option>
            </select>
            <select
                name="studyYear"
                value={newStudent.studyYear}
                onChange={handleInputChange}
                required
            >
                <option value="">Select Study Year</option>
                {studyYears.map(year => (
                    <option key={year} value={year}>{year}</option>
                ))}
            </select>
            <input
                type="number"
                name="group"
                placeholder="Group"
                value={newStudent.group}
                onChange={handleInputChange}
                required
            />
            <button type="submit">Submit</button>
            {createError && <p style={{ color: 'red' }}>{createError}</p>}
        </form>
    );
};

export default CreateStudent;