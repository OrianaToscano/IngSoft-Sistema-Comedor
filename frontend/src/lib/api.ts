export interface ApiError extends Error {
    data: any
    status: number
    statusText: string
}

export async function fetchApi(url: string, options: RequestInit = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        let errorData: any;
        let contentType = response.headers.get('content-type');

        try {
            if (contentType?.includes('application/json')) {
                errorData = await response.json();
            } else {
                errorData = { message: await response.text() };
            }
        } catch (e) {
            errorData = {
                message: `Error: ${response.status} ${response.statusText}`
            };
        }

        const error = new Error(errorData.message || `HTTP ${response.status}`);
        Object.assign(error, {
            data: errorData,
            status: response.status,
            statusText: response.statusText,
            url
        });

        throw error;
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}