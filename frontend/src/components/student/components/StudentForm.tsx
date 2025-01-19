import React from "react";

interface StudentFormProps {
    studyYears: number[];
    handleInputChange: (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => void;
    handleUpdateStudent: (e: React.FormEvent<HTMLFormElement>) => void;
}

const StudentForm: React.FC<StudentFormProps> = ({ studyYears, handleInputChange, handleUpdateStudent }) => {
    return (
        <form onSubmit={handleUpdateStudent} style={{ display: 'flex', flexDirection: 'column', justifyContent: 'flex-end', height: '100%' }}>
            <input
                type="text"
                name="firstName"
                placeholder="First Name"
                onChange={handleInputChange}
                style={{ marginBottom: '10px' }}
            />
            <input
                type="text"
                name="lastName"
                placeholder="Last Name"
                onChange={handleInputChange}
                style={{ marginBottom: '10px' }}
            />
            <select
                name="academicDegree"
                onChange={handleInputChange}
                style={{ marginBottom: '10px' }}
            >
                <option value="">Select Academic Degree</option>
                <option value="BACHELOR">BACHELOR</option>
                <option value="MASTER">MASTER</option>
            </select>
            <select
                name="studyYear"
                onChange={handleInputChange}
                style={{ marginBottom: '10px' }}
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
                onChange={handleInputChange}
                style={{ marginBottom: '10px' }}
            />
            <button type="submit">Update Student</button>
        </form>
    );
};

export default StudentForm;