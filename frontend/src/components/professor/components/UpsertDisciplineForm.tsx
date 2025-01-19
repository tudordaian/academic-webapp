import React, { useState } from "react";

interface UpsertDisciplineFormProps {
    onSubmit: (discipline: {
        code: string;
        disciplineOwnerId: number;
        disciplineName: string;
        studyYear: number;
        disciplineType: string;
        disciplineCategory: string;
        examType: string;
    }) => void;
    disciplineOwnerId: number;
}

const UpsertDisciplineForm: React.FC<UpsertDisciplineFormProps> = ({ onSubmit, disciplineOwnerId }) => {
    const [code, setCode] = useState("");
    const [name, setName] = useState("");
    const [category, setCategory] = useState("");
    const [type, setType] = useState("");
    const [examType, setExamType] = useState("");
    const [studyYear, setStudyYear] = useState(1);

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        onSubmit({
            code,
            disciplineOwnerId,
            disciplineName: name,
            studyYear,
            disciplineType: type,
            disciplineCategory: category,
            examType
        });
    };

    return (
        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', justifyContent: 'flex-end', height: '100%' }}>
            <h3 style={{ marginBottom: '20px' }}>Upsert Discipline</h3>
            <div style={{ marginBottom: '20px' }}>
                <label>Code:</label>
                <input type="text" value={code} onChange={(e) => setCode(e.target.value)} required />
            </div>
            <div style={{ marginBottom: '20px' }}>
                <label>Name:</label>
                <input type="text" value={name} onChange={(e) => setName(e.target.value)} required />
            </div>
            <div style={{ marginBottom: '20px' }}>
                <label>Study Year:</label>
                <input type="number" value={studyYear} onChange={(e) => setStudyYear(parseInt(e.target.value))} required />
            </div>
            <div style={{ marginBottom: '20px' }}>
                <label>Category:</label>
                <select value={category} onChange={(e) => setCategory(e.target.value)} required>
                    <option value="">Select Category</option>
                    <option value="FIELD">FIELD</option>
                    <option value="SPECIALTY">SPECIALTY</option>
                    <option value="ADJACENT">ADJACENT</option>
                </select>
            </div>
            <div style={{ marginBottom: '20px' }}>
                <label>Type:</label>
                <select value={type} onChange={(e) => setType(e.target.value)} required>
                    <option value="">Select Type</option>
                    <option value="REQUIRED">REQUIRED</option>
                    <option value="OPTIONAL">OPTIONAL</option>
                </select>
            </div>
            <div style={{ marginBottom: '20px' }}>
                <label>Exam Type:</label>
                <select value={examType} onChange={(e) => setExamType(e.target.value)} required>
                    <option value="">Select Exam Type</option>
                    <option value="EXAM">EXAM</option>
                    <option value="COLLOQUIUM">COLLOQUIUM</option>
                </select>
            </div>
            <button type="submit">Submit</button>
        </form>
    );
};

export default UpsertDisciplineForm;