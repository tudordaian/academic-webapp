import React from 'react';
import Professor from '../types/Professor.ts';

interface ProfessorInfoProps {
    professor: Professor;
    role: string;
}

const ProfessorInfo: React.FC<ProfessorInfoProps> = ({ professor, role }) => {
    return (
        <div>
            <p>Username: {professor.email}</p>
            <p>First name: {professor.firstName}</p>
            <p>Last name: {professor.lastName}</p>
            <p>Email: {professor.email}</p>
            <p>Teaching qualification: {professor.teachingQualification}</p>
            <p>Association type: {professor.associationType}</p>
            <p>Affiliation: {professor.affiliation}</p>
            <p>Role: {role}</p>
        </div>
    );
};

export default ProfessorInfo;