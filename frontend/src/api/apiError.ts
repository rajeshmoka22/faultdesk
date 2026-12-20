import type { ProblemDetail } from "../types/api";

export class ApiError extends Error {
    status: number;
    problem?: ProblemDetail | null;
    
    constructor(status: number, message: string, problem?: ProblemDetail) {
        super(message);
        this.status = status;
        this.problem = problem;
    }
}