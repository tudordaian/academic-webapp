import React, { useState } from "react";
import UserProps from "../../props/UserProps.ts";
import useFetchProfessor from "./hooks/useFetchProfessor.ts";
import useFetchDisciplines from "./hooks/useFetchDisciplines.ts";
import Student from "../student/types/Student.ts";
import UpsertDisciplineForm from "./components/UpsertDisciplineForm.tsx";
import ConfirmationModal from "../ConfirmationModal.tsx";
import ProfessorInfo from "./components/ProfessorInfo.tsx";
import ProfessorDisciplines from "./components/ProfessorDisciplines.tsx";
import DisciplineContent from "./components/DisciplineContent.tsx";
import DisciplineStudents from "./components/DisciplineStudents.tsx";
import useSaveEvaluations from "./hooks/useSaveEvaluations.ts";
import useUpsertDiscipline from "./hooks/useUpsertDiscipline.ts";
import useUploadFile from "./hooks/useUploadFile.ts";
import useShowDisciplineContent from "./hooks/useShowDisciplineContent.ts";
import useFetchDisciplineStudents from "./hooks/useFetchDisciplineStudents.ts";
import useDownloadFile from "./hooks/useDownloadFile.ts";
import useDeleteFile from "./hooks/useDeleteFile.ts";

interface ProfessorDiscipline {
    disciplineName: string;
    code: string;
    disciplineCategory: string;
    disciplineType: string;
    examType: string;
    links: { href: string }[];
}

const ProfessorPage: React.FC<UserProps> = ({ sub, role, token }) => {
    const { professor, loading, error } = useFetchProfessor(sub, token);
    const { disciplines, selectedComponent, setSelectedComponent, handleFetchDisciplines } = useFetchDisciplines(professor, token);
    const [disciplineContent, setDisciplineContent] = useState<any | null>(null);
    const [students, setStudents] = useState<Student[]>([]);
    const [selectedDisciplineName, setSelectedDisciplineName] = useState<string>("");
    const [showModal, setShowModal] = useState<boolean>(false);
    const [deleteUrl, setDeleteUrl] = useState<string>("");
    const [allDisciplines, setAllDisciplines] = useState<ProfessorDiscipline[]>([]);
    const [page, setPage] = useState<number>(0);
    const [totalPages, setTotalPages] = useState<number>(0);
    const { handleUpsertDiscipline } = useUpsertDiscipline(professor, token, handleFetchDisciplines);
    const { handleShowDisciplineContent } = useShowDisciplineContent(token, setDisciplineContent, setSelectedComponent);
    const { handleSaveEvaluations } = useSaveEvaluations(token, disciplineContent, handleShowDisciplineContent);
    const { handleUploadFile } = useUploadFile(token, disciplineContent, handleShowDisciplineContent);
    const { fetchDisciplineStudents } = useFetchDisciplineStudents(token, setSelectedDisciplineName, setStudents, setSelectedComponent);
    const { handleDownloadFile } = useDownloadFile(token);
    const { handleDeleteFile } = useDeleteFile(token, handleShowDisciplineContent, disciplineContent);
    const [type, setType] = useState<string>("");
    const [category, setCategory] = useState<string>("");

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


    const handleFetchAllDisciplines = async (page: number) => {
        if (professor) {
            let url = `${professor._links.all_disciplines.href}?page=${page}&size=6`;
            if (type) {
                url += `&type=${type}`;
            }
            if (category) {
                url += `&category=${category}`;
            }
            const response = await fetch(url, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            const data = await response.json();
            console.log("Fetched data", data);
            const disciplines = data.slice(0, 62);
            setAllDisciplines(disciplines);
            setPage(page);
            setTotalPages(data.length > 5 ? page + 2 : page + 1);
            setSelectedComponent("allDisciplines");
        }
    };

    const handleNextPage = () => {
        if (page < totalPages - 1) {
            handleFetchAllDisciplines(page + 1);
        }
    };

    const handlePrevPage = () => {
        if (page > 0) {
            handleFetchAllDisciplines(page - 1);
        }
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
                    <ProfessorInfo professor={professor} role={role} />
                    <UpsertDisciplineForm onSubmit={handleUpsertDiscipline} disciplineOwnerId={professor.id} />
                    <button onClick={handleFetchDisciplines}>Show Disciplines</button>
                    <button onClick={() => handleFetchAllDisciplines(0)}>Show All Disciplines</button>
                    {selectedComponent === "disciplines" && (
                        <ProfessorDisciplines
                            disciplines={disciplines}
                            handleShowDisciplineContent={handleShowDisciplineContent}
                            fetchDisciplineStudents={fetchDisciplineStudents}
                            confirmDeleteDiscipline={confirmDeleteDiscipline}
                        />
                    )}
                    <div>
                        <select value={type} onChange={(e) => setType(e.target.value)}>
                            <option value="">Select Type</option>
                            <option value="REQUIRED">REQUIRED</option>
                            <option value="OPTIONAL">OPTIONAL</option>
                        </select>
                        <select value={category} onChange={(e) => setCategory(e.target.value)}>
                            <option value="">Select Category</option>
                            <option value="FIELD">FIELD</option>
                            <option value="SPECIALTY">SPECIALTY</option>
                            <option value="ADJACENT">ADJACENT</option>
                        </select>
                    </div>
                    {selectedComponent === "allDisciplines" && (
                        <div>
                            <h2>All Disciplines</h2>
                            <ul>
                                {allDisciplines.length > 0 ? (
                                    allDisciplines.map((discipline, index) => (
                                        <li key={index}>
                                            <p>Discipline name: {discipline.disciplineName}</p>
                                            <p>Code: {discipline.code}</p>
                                            <p>Category: {discipline.disciplineCategory}</p>
                                            <p>Type: {discipline.disciplineType}</p>
                                            <p>Exam Type: {discipline.examType}</p>
                                        </li>
                                    ))
                                ) : (
                                    <p>No disciplines available.</p>
                                )}
                            </ul>
                            <button onClick={handlePrevPage} disabled={page === 0}>Previous</button>
                            <button onClick={handleNextPage} disabled={page >= totalPages - 1}>Next</button>
                        </div>
                    )}
                    {selectedComponent === "disciplineContent" && disciplineContent && (
                        <DisciplineContent
                            disciplineContent={disciplineContent}
                            handleSaveEvaluations={handleSaveEvaluations}
                            handleUploadFile={handleUploadFile}
                            handleDownloadFile={handleDownloadFile}
                            handleDeleteFile={handleDeleteFile}
                        />
                    )}
                    {selectedComponent === "students" && students.length > 0 && (
                        <DisciplineStudents
                            students={students}
                            selectedDisciplineName={selectedDisciplineName}
                        />
                    )}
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