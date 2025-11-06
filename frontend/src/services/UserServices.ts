import {useAccessTokenGetter} from "@/contexts/TokenContext.tsx";
import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";

import {BASE_API_URL} from "@/config/app-query-client";
import {User, UserSchema, UserProfile, UserProfileSchema, UserCreditUpdate, UserCreditUpdateSchema, UserPhotoUpdate, UserPhotoUpdateSchema} from "@/models/User";
import {fetchApi} from "@/lib/api";


export function useGetUsers() {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["users"],
        queryFn: async (): Promise<User[]> => {
            const url = `${BASE_API_URL}/users`;
            const options = {
                method: "GET",
                headers: {
                    Accept: "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            };
            const data = await fetchApi(url, options);
            return UserSchema.array().parse(data.results);
        },
    });
}


export function useGetUserProfile() {
    const getAccessToken = useAccessTokenGetter();

    return useQuery({
        queryKey: ["userProfile"],
        queryFn: async (): Promise<UserProfile> => {
            const url = `${BASE_API_URL}/users/profile`;
            const options = {
                method: "GET",
                headers: {
                    Accept: "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            };
            const data = await fetchApi(url, options);
            return UserProfileSchema.parse(data.results);
        },
        staleTime: Infinity,
        refetchOnMount: false,
        refetchOnWindowFocus: false,
        refetchOnReconnect: false,
    });
}


export function useUpdateRole() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (payload: { username: string }) => {
            const url = `${BASE_API_URL}/users/${payload.username}`;
            const options = {
                method: "PATCH",
                headers: {
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["users"]}),
    });
}


export function useUpdateCredit() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (payload: { addedCredit: UserCreditUpdate }) => {
            const parsed = UserCreditUpdateSchema.parse(payload.addedCredit);
            const url = `${BASE_API_URL}/users/credit`;
            const options = {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(parsed),
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["userProfile"]}),
    });
}

export function useUpdatePhoto() {
    const getAccessToken = useAccessTokenGetter();
    const qc = useQueryClient();

    return useMutation({
        mutationFn: async (payload: { newUrl: UserPhotoUpdate }) => {
            const parsed = UserPhotoUpdateSchema.parse(payload.newUrl);
            const url = `${BASE_API_URL}/users/profile`;
            const options = {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${await getAccessToken()}`,
                },
                body: JSON.stringify(parsed),
            };
            return fetchApi(url, options);
        }, onSuccess: () => qc.invalidateQueries({queryKey: ["userProfile"]}),
    });
}
