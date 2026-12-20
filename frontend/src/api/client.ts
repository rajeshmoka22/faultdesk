import { useUserStore } from "../store/userUserStore";
import type { ProblemDetail } from "../types/api";
import { ApiError } from "./apiError";

const BASE_URL = 'http://localhost:8080';

export async function apiFetch<T>(path: string, init: RequestInit = {}): Promise<T> {
    const currentUser = useUserStore.getState().currentUser;
    const headers = new Headers(init.headers);

    if (init.body && !(headers.has('Content-Type'))) {
        headers.set('Content-Type', 'application/json');
    }

    if (currentUser && !path.startsWith('/api/v1/lookup/')) {
        headers.set('X-User-Id', currentUser.id);
    }

    const res = await fetch(`${BASE_URL}${path}`, { ...init, headers });
    if (!res.ok) {
        let problem: ProblemDetail | undefined;
        try {
            problem = await res.json() as ProblemDetail;
        } catch {
            // Ignore JSON parse errors
        }
        throw new ApiError(
            res.status,
            problem?.detail ?? problem?.title ?? `Request failed (${res.status})`,
            problem
        );
    }
    return (await res.json()) as T;
}