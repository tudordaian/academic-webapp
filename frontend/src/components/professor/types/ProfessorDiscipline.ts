interface ProfessorDiscipline {
    code: string,
    disciplineOwnerId: number,
    disciplineName: string,
    studyYear: number,
    disciplineType: string,
    disciplineCategory: string,
    examType: string,
    links: [
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string }
    ]
}

export default ProfessorDiscipline;