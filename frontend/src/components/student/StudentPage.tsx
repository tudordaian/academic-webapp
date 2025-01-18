import React, { useEffect, useState } from "react";
import UserProps from "../../props/UserProps.ts";
import useFetchStudent from "./hooks/useFetchStudent.ts";
import Student from "./types/Student.ts";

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
        if (student) {
            const response = await fetch(student._links.disciplines.href, {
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
                    <p>Username: {student.email}</p>
                    <p>First Name: {student.firstName}</p>
                    <p>Last Name: {student.lastName}</p>
                    <p>Academic Degree: {student.academicDegree}</p>
                    <p>Study Year: {student.studyYear}</p>
                    <p>Group: {student.group}</p>
                    <p>Role: {role}</p>
                    {updateError && <p style={{ color: 'red' }}>{updateError}</p>}
                    <form onSubmit={handleUpdateStudent}>
                        <input
                            type="text"
                            name="firstName"
                            placeholder="First Name"
                            onChange={handleInputChange}
                        />
                        <input
                            type="text"
                            name="lastName"
                            placeholder="Last Name"
                            onChange={handleInputChange}
                        />
                        <select
                            name="academicDegree"
                            onChange={handleInputChange}
                        >
                            <option value="">Select Academic Degree</option>
                            <option value="BACHELOR">BACHELOR</option>
                            <option value="MASTER">MASTER</option>
                        </select>
                        <select
                            name="studyYear"
                            onChange={handleInputChange}
                        >
                            <option value="">Select Study Year</option>
                            {studyYears.map(year => (
                                <option key={year} value={year}>{year}</option>
                            ))}
                        </select>
                        <input
                            type="number"
                            name="group"
                            placeholder="Group"
                            onChange={handleInputChange}
                        />
                        <button type="submit">Update Student</button>
                    </form>
                    <button onClick={handleFetchDisciplines}>Fetch Disciplines</button>
                    {disciplines.length > 0 && (
                        <div>
                            <h2>Disciplines</h2>
                            <ul>
                                {disciplines.map((discipline, index) => (
                                    <li key={index}>
                                        <p>Code: {discipline.code}</p>
                                        <p>Category: {discipline.disciplineCategory}</p>
                                        <p>Name: {discipline.disciplineName}</p>
                                        <p>Type: {discipline.disciplineType}</p>
                                        <p>Exam Type: {discipline.examType}</p>
                                        <button onClick={() => handleShowDisciplineContent(discipline.links[0].href)}>
                                            Show Content
                                        </button>
                                    </li>
                                ))}
                            </ul>
                        </div>
                    )}
                    {disciplineContent && (
                        <div>
                            <h2>Discipline Content</h2>
                            <h3>Course Resources</h3>
                            <table>
                                <thead>
                                <tr>
                                    <th>Title</th>
                                </tr>
                                </thead>
                                <tbody>
                                {disciplineContent.course_resources.map((resource: any, index: number) => (
                                    <tr key={index}>
                                        <td>{resource.title}</td>
                                        <td>
                                            <button onClick={() => handleDownloadFile(resource.file)}>
                                                Download
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                            <h3>Lab Resources</h3>
                            <table>
                                <thead>
                                <tr>
                                    <th>Title</th>
                                </tr>
                                </thead>
                                <tbody>
                                {disciplineContent.lab_resources.map((resource: any, index: number) => (
                                    <tr key={index}>
                                        <td>{resource.title}</td>
                                        <td>
                                            <button onClick={() => handleDownloadFile(resource.file)}>
                                                Download
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
};

export default StudentPage;