import React, { useState } from "react";
import UserProps from "../../props/UserProps.ts";
import useFetchProfessor from "./hooks/useFetchProfessor.ts";
import ProfessorDiscipline from "./types/ProfessorDiscipline.ts";
import Student from "../student/types/Student.ts";
import EvaluationForm from "./components/EvaluationForm.tsx";
import UpsertDisciplineForm from "./components/UpsertDisciplineForm.tsx";
import ConfirmationModal from "../ConfirmationModal.tsx"; // Adjust the import path as needed

const ProfessorPage: React.FC<UserProps> = ({ sub, role, token }) => {
    const { professor, loading, error } = useFetchProfessor(sub, token);
    const [disciplines, setDisciplines] = useState<ProfessorDiscipline[]>([]);
    const [disciplineContent, setDisciplineContent] = useState<any | null>(null);
    const [students, setStudents] = useState<Student[]>([]);
    const [selectedDisciplineName, setSelectedDisciplineName] = useState<string>("");
    const [showModal, setShowModal] = useState<boolean>(false);
    const [deleteUrl, setDeleteUrl] = useState<string>("");

    const handleFetchDisciplines = async () => {
        if (professor) {
            const response = await fetch(professor._links.disciplines.href, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            const data = await response.json();
            setDisciplines(data);
        }
    };

    const handleShowDisciplineContent = async (href: string) => {
        const response = await fetch(href, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const data = await response.json();
        setDisciplineContent(data);
    };

    const handleSaveEvaluations = async (updatedEvaluations: { [key: string]: number }) => {
        if (!disciplineContent) return;

        const updateUrl = disciplineContent._links.update.href;
        const response = await fetch(updateUrl, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify({ evaluations: updatedEvaluations })
        });

        if (response.ok) {
            await handleShowDisciplineContent(disciplineContent._links.self.href);
        } else {
            console.error("Failed to update evaluations");
        }
    };

    const handleDownloadFile = async (fileUrl: string) => {
        const response = await fetch(fileUrl, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileUrl.split('?filename=')[1];
        document.body.appendChild(a);
        a.click();
    };

    const handleUploadFile = async (event: React.ChangeEvent<HTMLInputElement>, resourceType: 'course' | 'lab') => {
        const files = event.target.files;
        if (!files || files.length === 0) return;

        const formData = new FormData();
        const fileNames: string[] = [];

        for (let i = 0; i < files.length; i++) {
            formData.append(`${resourceType}_files`, files[i]);
            const fileNameWithoutExtension = files[i].name.split('.').slice(0, -1).join('.');
            fileNames.push(fileNameWithoutExtension);
        }

        formData.append(`${resourceType}_titles`, JSON.stringify(fileNames));
        const uploadUrl = disciplineContent._links['upload-file'].href;
        const response = await fetch(uploadUrl, {
            method: 'POST',
            headers: {
                Authorization: `Bearer ${token}`
            },
            body: formData
        });
        if (response.ok) {
            await handleShowDisciplineContent(disciplineContent._links.self.href);
        } else {
            console.error("Failed to upload files");
        }
    };

    const handleDeleteFile = async (deleteUrl: string) => {
        const response = await fetch(deleteUrl, {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        if (response.ok) {
            await handleShowDisciplineContent(disciplineContent._links.self.href);
        } else {
            console.error("Failed to delete file");
        }
    };

    const fetchDisciplineStudents = async (href: string, disciplineName: string) => {
        console.log("Fetching students for discipline:", href);
        setSelectedDisciplineName(disciplineName);
        const response = await fetch(href, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const data = await response.json();
        console.log("Students:", data);
        setStudents(data);
    };

    const handleUpsertDiscipline = async (discipline: {
        code: string;
        disciplineOwnerId: number;
        disciplineName: string;
        studyYear: number;
        disciplineType: string;
        disciplineCategory: string;
        examType: string;
    }) => {
        if (!professor) return;

        const response = await fetch(professor._links.upsert_discipline.href, {
            method: professor._links.upsert_discipline.type,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(discipline)
        });

        if (response.ok) {
            await handleFetchDisciplines();
        } else {
            console.error("Failed to upsert discipline");
        }
    };

    const handleDeleteDiscipline = async () => {
        const response = await fetch(deleteUrl, {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        if (response.ok) {
            await handleFetchDisciplines();
        } else {
            console.error("Failed to delete discipline");
        }
        setShowModal(false);
    };

    const confirmDeleteDiscipline = (url: string) => {
        setDeleteUrl(url);
        setShowModal(true);
    };

    if (loading) {
        return <div>Loading...</div>;
    }

    if (error) {
        return <div>Error: {error}</div>;
    }

    return (
        <div>
            <h1>Professor Page</h1>
            {professor && (
                <div>
                    <p>Username: {professor.email}</p>
                    <p>First name: {professor.firstName}</p>
                    <p>Last name: {professor.lastName}</p>
                    <p>Email: {professor.email}</p>
                    <p>Teaching qualification: {professor.teachingQualification}</p>
                    <p>Association type: {professor.associationType}</p>
                    <p>Affiliation: {professor.affiliation}</p>
                    <p>Role: {role}</p>
                    <button onClick={handleFetchDisciplines}>Fetch Disciplines</button>

                    {disciplines.length > 0 && (
                        <div>
                            <h2>Disciplines</h2>
                            <ul>
                                {disciplines.map((discipline, index) => (
                                    <li key={index}>
                                        <p>Discipline name: {discipline.disciplineName}</p>
                                        <p>Code: {discipline.code}</p>
                                        <p>Category: {discipline.disciplineCategory}</p>
                                        <p>Type: {discipline.disciplineType}</p>
                                        <p>Exam Type: {discipline.examType}</p>
                                        <button onClick={() => handleShowDisciplineContent(discipline.links[0].href)}>
                                            Show Content
                                        </button>
                                        <button onClick={() => fetchDisciplineStudents(discipline.links[3].href, discipline.disciplineName)}>
                                            Show Students
                                        </button>
                                        <button onClick={() => confirmDeleteDiscipline(discipline.links[5].href)}>
                                            Delete Discipline
                                        </button>
                                    </li>
                                ))}
                            </ul>
                        </div>
                    )}
                    {disciplineContent && (
                        <div>
                            <h3>Discipline evaluations</h3>
                            <EvaluationForm evaluations={disciplineContent.evaluations} onSave={handleSaveEvaluations} />
                            <h2>Discipline Content</h2>
                            <h3>Course Resources</h3>
                            <input type="file" multiple onChange={(e) => handleUploadFile(e, 'course')} />
                            <table>
                                <thead>
                                <tr>
                                    <th>Title</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                {disciplineContent.course_resources && disciplineContent.course_resources.map((resource: { title: string; file: string; deleteFileUrl: string }, index: number) => (
                                    <tr key={index}>
                                        <td>{resource.title}</td>
                                        <td>
                                            <button onClick={() => handleDownloadFile(resource.file)}>Download</button>
                                            <button onClick={() => handleDeleteFile(resource.deleteFileUrl)}>Delete</button>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                            <h3>Lab Resources</h3>
                            <input type="file" multiple onChange={(e) => handleUploadFile(e, 'lab')} />
                            <table>
                                <thead>
                                <tr>
                                    <th>Title</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                {disciplineContent.lab_resources && disciplineContent.lab_resources.map((resource: { title: string; file: string; deleteFileUrl: string }, index: number) => (
                                    <tr key={index}>
                                        <td>{resource.title}</td>
                                        <td>
                                            <button onClick={() => handleDownloadFile(resource.file)}>Download</button>
                                            <button onClick={() => handleDeleteFile(resource.deleteFileUrl)}>Delete</button>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                    {students.length > 0 && (
                        <div>
                            <h2>{selectedDisciplineName} students</h2>
                            <ul>
                                {students.map((student, index) => (
                                    <li key={index}>
                                        <p>Username: {student.email}</p>
                                        <p>First Name: {student.firstName}</p>
                                        <p>Last Name: {student.lastName}</p>
                                        <p>Academic Degree: {student.academicDegree}</p>
                                        <p>Study Year: {student.studyYear}</p>
                                        <p>Group: {student.group}</p>
                                    </li>
                                ))}
                            </ul>
                        </div>
                    )}
                    <UpsertDisciplineForm onSubmit={handleUpsertDiscipline} disciplineOwnerId={professor.id} />
                </div>
            )}
            <ConfirmationModal
                show={showModal}
                onConfirm={handleDeleteDiscipline}
                onCancel={() => setShowModal(false)}
                message="Are you sure you want to delete this discipline?"
            />
        </div>
    );
}

export default ProfessorPage;