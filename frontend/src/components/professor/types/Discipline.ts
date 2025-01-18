interface Discipline {
    code: string,
    disciplineOwnerId: number,
    disciplineName: string,
    studyYear: number,
    disciplineType: string,
    disciplineCategory: string,
    examType: string,
    _links: {
        mongo: {
            href: string,
            type: string
        };
        self: {
            href: string,
            type: string
        };
        parent: {
            href: string,
            type: string
        };
        "discipline's students": {
            href: string,
            type: string
        };
        create: {
            href: string,
            type: string
        };
        update: {
            href: string,
            type: string
        };
        delete: {
            href: string,
            type: string
        }
    }
}

export default Discipline;