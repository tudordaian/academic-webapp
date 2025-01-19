interface DisciplineLink {
    rel: string;
    href: string;
    type: string;
}

interface ProfessorDiscipline {
    code: string,
    disciplineOwnerId: number,
    disciplineName: string,
    studyYear: number,
    disciplineType: string,
    disciplineCategory: string,
    examType: string,
    links: DisciplineLink[];
}

export default ProfessorDiscipline;