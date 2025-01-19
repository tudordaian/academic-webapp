interface StudentLink {
    rel: string;
    href: string;
    type: string;
}

interface Student {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    academicDegree: string;
    studyYear: number;
    group: number;
    _links: {
        self: {
            href: string;
            type: string;
        };
        parent: {
            href: string;
            type: string;
        };
        disciplines: {
            href: string;
            type: string;
        };
        create: {
            href: string;
            type: string;
        };
        update: {
            href: string;
            type: string;
        };
        delete: {
            href: string;
            type: string;
        };
    };
    links: StudentLink[];
}

export default Student;