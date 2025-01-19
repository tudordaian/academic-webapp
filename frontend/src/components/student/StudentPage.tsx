import React, { useEffect, useState } from "react";
import UserProps from "../../props/UserProps.ts";
import useFetchStudent from "./hooks/useFetchStudent.ts";
import Student from "./types/Student.ts";
import DisciplineContent from "./components/DisciplineContent.tsx";
import StudentForm from "./components/StudentForm.tsx";

const StudentPage: React.FC<UserProps> = ({ sub, role, token }) => {
    const { student, loading, error, fetchStudent } = useFetchStudent(sub, token);
    const [updatedFields, setUpdatedFields] = useState<Partial<Student>>({});
    const [studyYears, setStudyYears] = useState<number[]>([]);
    const [updateError, setUpdateError] = useState<string | null>(null);
    const [disciplines, setDisciplines] = useState<any[]>([]);
    const [disciplineContent, setDisciplineContent] = useState<any | null>(null);

    useEffect(() => {
        if (updatedFields.academicDegree === "MASTER") {
            setStudyYears([5]);
        } else if (updatedFields.academicDegree === "BACHELOR") {
            setStudyYears([1, 2, 3, 4]);
        } else {
            setStudyYears([]);
        }
    }, [updatedFields.academicDegree]);

    const handleUpdateStudent = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (student) {
            try {
                const response = await fetch(student._links.update.href, {
                    method: student._links.update.type,
                    headers: {
                        Authorization: `Bearer ${token}`,
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(updatedFields)
                });

                if (!response.ok) {
                    const errorData = await response.json();
                    setUpdateError(errorData.error);
                } else {
                    const data = await response.json();
                    console.log("Updated Student:", data);
                    setUpdateError(null);
                    await fetchStudent();
                }
            } catch (err) {
                setUpdateError("error");
            }
        }
    };

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
        const { name, value } = e.target;
        setUpdatedFields((prevFields) => ({
            ...prevFields,
            [name]: value,
        }));
    };

    const handleFetchDisciplines = async () => {
        if (disciplineContent) {
            setDisciplineContent(null);
        } else if (student) {
            const response = await fetch(student._links.disciplines.href, {
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });
            const data = await response.json();
            console.log("Disciplines:", data);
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

    const handleDownloadFile = async (fileUrl: string) => {
        const response = await fetch(fileUrl, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        const blob = await response.blob(); // response ul e convertit la un obiect de tip blob
        const url = window.URL.createObjectURL(blob);   // se creaza url-ul pentru a putea fi descarcat
        const a = document.createElement('a');
        a.href = url;
        a.download = fileUrl.split('?filename=')[1];  // atributul de download e setat pt filename ul extras
        document.body.appendChild(a);
        a.click();
    };

    if (loading) {
        return <div>Loading...</div>;
    }

    if (error) {
        return <div>Error: {error}</div>;
    }

    return (
        <div>
            <h1>Student Page</h1>
            {student && (
                <div>
                    <div style={{ marginBottom: '20px', display: 'flex', justifyContent: 'space-between' }}>
                        <div style={{ flex: 1 }}>
                            <p>Username: {student.email}</p>
                            <p>First Name: {student.firstName}</p>
                            <p>Last Name: {student.lastName}</p>
                            <p>Academic Degree: {student.academicDegree}</p>
                            <p>Study Year: {student.studyYear}</p>
                            <p>Group: {student.group}</p>
                            <p>Role: {role}</p>
                            {updateError && <p style={{ color: 'red' }}>{updateError}</p>}
                        </div>
                        <div style={{ flex: 1 }}>
                            <StudentForm
                                studyYears={studyYears}
                                handleInputChange={handleInputChange}
                                handleUpdateStudent={handleUpdateStudent}
                            />
                        </div>
                    </div>
                    <button onClick={handleFetchDisciplines}>Your disciplines</button>
                    {disciplines.length > 0 && !disciplineContent && (
                        <div>
                            <h2>Disciplines</h2>
                            <ul>
                                {disciplines.map((discipline, index) => (
                                    <li key={index} style={{ display: 'flex', justifyContent: 'space-between' }}>
                                        <div style={{ border: '1px solid white', display: 'flex', flexDirection: 'column', width: '650px', height: '200px' }}>
                                            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                                <p style={{ marginRight: '10px' }}>Name: {discipline.disciplineName}</p>
                                                <p style={{ marginRight: '10px' }}>Code: {discipline.code}</p>
                                                <p>Category: {discipline.disciplineCategory}</p>
                                            </div>
                                            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                                                <p style={{ marginRight: '10px' }}>Type: {discipline.disciplineType}</p>
                                                <p>Exam Type: {discipline.examType}</p>
                                            </div>
                                            <button onClick={() => handleShowDisciplineContent(discipline.links[0].href)}>Show Content</button>
                                        </div>
                                    </li>
                                ))}
                            </ul>
                        </div>
                    )}
                    {disciplineContent && (
                        <DisciplineContent
                            disciplineContent={disciplineContent}
                            handleDownloadFile={handleDownloadFile}
                        />
                    )}
                </div>
            )}
        </div>
    );
};

export default StudentPage;