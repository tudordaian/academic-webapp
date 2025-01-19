import React, { useState, useEffect } from "react";
import UserProps from "../../props/UserProps.ts";
import Student from "../student/types/Student.ts";
import Professor from "../professor/types/Professor.ts";
import CreateStudent from "../student/components/CreateStudent.tsx";
import CreateProfessor from "../student/components/CreateProfessor.tsx";
import ShowStudents from "../student/components/ShowStudents.tsx";
import ShowProfessors from "../student/components/ShowProfessors.tsx";

const AdminPage: React.FC<UserProps> = ({ token }) => {
    const [students, setStudents] = useState<Student[]>([]);
    const [professors, setProfessors] = useState<Professor[]>([]);
    const [page, setPage] = useState<number>(0);
    const [totalPages, setTotalPages] = useState<number>(0);
    const [showCreateForm, setShowCreateForm] = useState<string | null>(null);
    const [newStudent, setNewStudent] = useState<Partial<Student>>({
        firstName: "",
        lastName: "",
        email: "",
        academicDegree: "",
        studyYear: 0,
        group: 0
    });
    const [newProfessor, setNewProfessor] = useState<Partial<Professor>>({
        firstName: "",
        lastName: "",
        email: "",
        teachingQualification: "",
        associationType: "",
        affiliation: ""
    });
    const [studyYears, setStudyYears] = useState<number[]>([]);
    const [createError, setCreateError] = useState<string | null>(null);
    const [selectedComponent, setSelectedComponent] = useState<string>("students");
    const [qualification, setQualification] = useState<string>("");
    const [firstName, setFirstName] = useState<string>("");

    useEffect(() => {
        handleFetchAllStudents(0);
        handleFetchAllProfessors(0);
    }, []);

    useEffect(() => {
        if (newStudent.academicDegree === "MASTER") {
            setStudyYears([5]);
        } else if (newStudent.academicDegree === "BACHELOR") {
            setStudyYears([1, 2, 3, 4]);
        } else {
            setStudyYears([]);
        }
    }, [newStudent.academicDegree]);

    const handleFetchAllStudents = async (page: number) => {
        const url = `http://localhost:8080/api/academicdb/students/all?page=${page}&size=6`;
        const response = await fetch(url, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const data = await response.json();
        setStudents(data.slice(0, 6));
        setPage(page);
        setTotalPages(data.length > 5 ? page + 2 : page + 1);
        setSelectedComponent("students");
    };

    const handleFetchAllProfessors = async (page: number) => {
        let url = `http://localhost:8080/api/academicdb/professors/all?page=${page}&size=6`;
        if (qualification) {
            url += `&qualification=${qualification}`;
        }
        if (firstName) {
            url += `&first_name=${firstName}`;
        }
        const response = await fetch(url, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const data = await response.json();
        setProfessors(data.slice(0, 6));
        setPage(page);
        setTotalPages(data.length > 5 ? page + 2 : page + 1);
        setSelectedComponent("professors");
    };

    const handleCreateStudent = async (event: React.FormEvent) => {
        event.preventDefault();
        const url = students[0].links[3].href;
        const response = await fetch(url, {
            method: students[0].links[3].type,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(newStudent)
        });
        if (response.ok) {
            handleFetchAllStudents(page);
            setShowCreateForm(null);
            setNewStudent({ firstName: "", lastName: "", email: "", academicDegree: "", studyYear: 0, group: 0 });
            setCreateError(null);
        } else {
            const errorData = await response.json();
            setCreateError(errorData.error);
        }
    };

    const handleCreateProfessor = async (event: React.FormEvent) => {
        event.preventDefault();
        const url = professors[0].links[4].href;
        const response = await fetch(url, {
            method: professors[0].links[4].type,
            headers: {
                'Content-Type': 'application/json',
                Authorization: `Bearer ${token}`
            },
            body: JSON.stringify(newProfessor)
        });
        if (response.ok) {
            handleFetchAllProfessors(page);
            setShowCreateForm(null);
            setNewProfessor({ firstName: "", lastName: "", email: "", teachingQualification: "", associationType: "", affiliation: "" });
            setCreateError(null);
        } else {
            const errorData = await response.json();
            setCreateError(errorData.error);
        }
    };

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
        const { name, value } = e.target;
        setNewStudent((prevFields) => ({
            ...prevFields,
            [name]: value,
        }));
        setNewProfessor((prevFields) => ({
            ...prevFields,
            [name]: value,
        }));
    };

    const handleDeleteStudent = async (url: string) => {
        const response = await fetch(url, {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        if (response.ok) {
            setStudents(students.filter(student => student.links[5].href !== url));
        } else {
            console.error("Failed to delete student");
        }
    };

    const handleDeleteProfessor = async (url: string) => {
        const response = await fetch(url, {
            method: 'DELETE',
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        if (response.ok) {
            setProfessors(professors.filter(professor => professor.links[6].href !== url));
        } else {
            console.error("Failed to delete professor");
        }
    };

    const handleNextPage = () => {
        if (page < totalPages - 1) {
            if (selectedComponent === "students") {
                handleFetchAllStudents(page + 1);
            } else {
                handleFetchAllProfessors(page + 1);
            }
        }
    };

    const handlePrevPage = () => {
        if (page > 0) {
            if (selectedComponent === "students") {
                handleFetchAllStudents(page - 1);
            } else {
                handleFetchAllProfessors(page - 1);
            }
        }
    };

    return (
        <div>
            <h1>Admin Page</h1>
            <button onClick={() => handleFetchAllStudents(0)}>Show All Students</button>
            <div>
                <select name="qualification" value={qualification} onChange={(e) => setQualification(e.target.value)}>
                    <option value="">Select Qualification</option>
                    <option value="CONF">CONF</option>
                    <option value="PROF">PROF</option>
                    <option value="ASIST">ASIST</option>
                </select>
                <input
                    type="text"
                    name="first_name"
                    placeholder="First Name"
                    value={firstName}
                    onChange={(e) => setFirstName(e.target.value)}
                />
                <button onClick={() => handleFetchAllProfessors(0)}>Show All Professors</button>
            </div>
            <button onClick={() => setShowCreateForm("student")}>Create Student</button>
            <button onClick={() => setShowCreateForm("professor")}>Create Professor</button>
            {showCreateForm === "student" && (
                <CreateStudent
                    newStudent={newStudent}
                    studyYears={studyYears}
                    createError={createError}
                    handleInputChange={handleInputChange}
                    handleCreateStudent={handleCreateStudent}
                />
            )}
            {showCreateForm === "professor" && (
                <CreateProfessor
                    newProfessor={newProfessor}
                    createError={createError}
                    handleInputChange={handleInputChange}
                    handleCreateProfessor={handleCreateProfessor}
                />
            )}
            {selectedComponent === "students" && (
                <ShowStudents
                    students={students}
                    handleDeleteStudent={handleDeleteStudent}
                />
            )}
            {selectedComponent === "professors" && (
                <ShowProfessors
                    professors={professors}
                    handleDeleteProfessor={handleDeleteProfessor}
                />
            )}
            <button onClick={handlePrevPage} disabled={page === 0}>Previous</button>
            <button onClick={handleNextPage} disabled={page >= totalPages - 1}>Next</button>
        </div>
    );
};

export default AdminPage;