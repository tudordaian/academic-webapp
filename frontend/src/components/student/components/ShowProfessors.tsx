import React from 'react';
import Professor from '../types/Professor.ts';

interface ShowProfessorsProps {
    professors: Professor[];
    handleDeleteProfessor: (url: string) => void;
}

const ShowProfessors: React.FC<ShowProfessorsProps> = ({ professors, handleDeleteProfessor }) => {
    return (
        <ul>
            <h2>Professors</h2>
            {professors && professors.length > 0 ? (
                professors.map((professor) => (
                    <li key={professor.id}>
                        <p>First name: {professor.firstName}</p>
                        <p>Last name: {professor.lastName}</p>
                        <p>Email: {professor.email}</p>
                        <p>Teaching Qualification: {professor.teachingQualification}</p>
                        <p>Association Type: {professor.associationType}</p>
                        <p>Affiliation: {professor.affiliation}</p>
                        <button onClick={() => handleDeleteProfessor(professor.links[6].href)}>Delete Professor</button>
                    </li>
                ))
            ) : (
                <p>No professors available.</p>
            )}
        </ul>
    );
};

export default ShowProfessors;