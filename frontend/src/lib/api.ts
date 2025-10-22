export async function fetchApi(url: string, options: RequestInit = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        let errorMessage = `Error: ${response.status} ${response.statusText}`;

        try {
            const errorData = await response.json();
            errorMessage = errorData.message || errorData.error || errorMessage;
        } catch (e) {
            console.warn(`Could not parse error response body as JSON for ${response.status} error.`, e);
        }

        throw new Error(errorMessage);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}
