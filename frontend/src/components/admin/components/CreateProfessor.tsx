import React from 'react';
import Professor from '../../professor/types/Professor.ts';

interface CreateProfessorProps {
    newProfessor: Partial<Professor>;
    createError: string | null;
    handleInputChange: (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => void;
    handleCreateProfessor: (event: React.FormEvent) => void;
}

const CreateProfessor: React.FC<CreateProfessorProps> = ({
                                                             newProfessor,
                                                             createError,
                                                             handleInputChange,
                                                             handleCreateProfessor
                                                         }) => {
    return (
        <form onSubmit={handleCreateProfessor}>
            <input
                type="text"
                name="firstName"
                placeholder="First Name"
                value={newProfessor.firstName}
                onChange={handleInputChange}
                required
            />
            <input
                type="text"
                name="lastName"
                placeholder="Last Name"
                value={newProfessor.lastName}
                onChange={handleInputChange}
                required
            />
            <input
                type="email"
                name="email"
                placeholder="Email"
                value={newProfessor.email}
                onChange={handleInputChange}
                required
            />
            <select
                name="teachingQualification"
                value={newProfessor.teachingQualification}
                onChange={handleInputChange}
                required
            >
                <option value="">Select Teaching Qualification</option>
                <option value="CONF">CONF</option>
                <option value="PROF">PROF</option>
                <option value="ASIST">ASIST</option>
            </select>
            <select
                name="associationType"
                value={newProfessor.associationType}
                onChange={handleInputChange}
                required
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
                value={newProfessor.affiliation}
                onChange={handleInputChange}
                required
            />
            <button type="submit">Submit</button>
            {createError && <p style={{ color: 'red' }}>{createError}</p>}
        </form>
    );
};

export default CreateProfessor;