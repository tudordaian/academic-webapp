import React from 'react';
import Professor from '../../professor/types/Professor.ts';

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
                    <li key={professor.id} style={{ display: 'flex', justifyContent: 'space-between' }}>
                        <div style={{ border: '1px solid white', display: 'flex', flexDirection: 'column', width: '650px', height: '200px' }}>
                            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                <p style={{ marginRight: '10px' }}>First name: {professor.firstName}</p>
                                <p style={{ marginRight: '10px' }}>Last name: {professor.lastName}</p>
                                <p>Email: {professor.email}</p>
                            </div>
                            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                <p style={{ marginRight: '10px' }}>Teaching Qualification: {professor.teachingQualification}</p>
                                <p style={{ marginRight: '10px' }}>Association Type: {professor.associationType}</p>
                                <p>Affiliation: {professor.affiliation}</p>
                            </div>
                            <button onClick={() => handleDeleteProfessor(professor.links[6].href)}>Delete Professor</button>
                        </div>
                    </li>
                ))
            ) : (
                <p>No professors available.</p>
            )}
        </ul>
    );
};

export default ShowProfessors;