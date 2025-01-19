import React from "react";

interface ProfessorFormProps {
    handleInputChange: (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => void;
    handleUpdateProfessor: (e: React.FormEvent<HTMLFormElement>) => void;
}

const ProfessorForm: React.FC<ProfessorFormProps> = ({ handleInputChange, handleUpdateProfessor }) => {
    return (
        <form onSubmit={handleUpdateProfessor} style={{ display: 'flex', flexDirection: 'column', justifyContent: 'flex-end', height: '100%' }}>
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
                name="teachingQualification"
                onChange={handleInputChange}
                style={{ marginBottom: '10px' }}
            >
                <option value="">Select Teaching Qualification</option>
                <option value="CONF">CONF</option>
                <option value="PROF">PROF</option>
                <option value="ASIST">ASIST</option>
            </select>
            <select
                name="associationType"
                onChange={handleInputChange}
                style={{ marginBottom: '10px' }}
            >
                <option value="">Select Association Type</option>
                <option value="OWNER">OWNER</option>
                <option value="EXTERNAL">EXTERNAL</option>
                <option value="ASSOCIATE">ASSOCIATE</option>
            </select>
            <input
                type="text"
                name="affiliation"
                placeholder="Affiliation"
                onChange={handleInputChange}
                style={{ marginBottom: '10px' }}
            />
            <button type="submit">Update Professor</button>
        </form>
    );
};

export default ProfessorForm;