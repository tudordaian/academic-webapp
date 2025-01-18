interface DisciplineContents {
    id: string,
    name: string,
    code: string,
    evaluations: {
        project: number,
        exam: number
    },
    course_resources: [],
    lab_resources: [],
    _links: {
        self: {
            href: string,
            type: string
        },
        create: {
            href: string,
            type: string
        },
        update: {
            href: string,
            type: string
        },
        "upload-file": {
            href: string,
            type: string
        },
        delete: {
            href: string,
            type: string
        }
    }
}