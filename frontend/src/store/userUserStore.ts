import {create} from 'zustand';
import type { User } from '../types/api';

interface UserState {
    users: User[];
    currentUser: User | null;
    setUsers: (users: User[]) => void;
    setCurrentUser: (user: User | null) => void;
}

export const useUserStore = create<UserState>((set) => ({
    users: [],
    currentUser: null,
    setUsers: (users) => set((state) => ({
        users,
        currentUser: state.currentUser ?? users[0] ?? null
    })),
    setCurrentUser: (user) => set({ currentUser: user }),
}))

export const useCurrentUser = () => useUserStore((state) => state.currentUser);
export const useUsers = () => useUserStore((state) => state.users);
