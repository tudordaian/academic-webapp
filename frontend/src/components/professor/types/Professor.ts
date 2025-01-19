interface Professor {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    teachingQualification: string;
    associationType: string;
    affiliation: string;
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
        all_disciplines: {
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
        upsert_discipline: {
            href: string;
            type: string;
        }
    }
    links:[
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string },
        { rel: string, href: string, type: string }
    ]
}

export default Professor