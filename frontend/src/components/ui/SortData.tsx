export type SortDirection = 'asc' | 'desc';

export function sortData<T>(
    data: T[] | undefined,
    key: keyof T | string,
    direction: SortDirection,
    getValue?: (item: T, key: keyof T | string) => any
): T[] {
    if (!data) return [];

    return [...data].sort((a, b) => {
        let aVal = getValue ? getValue(a, key) : a[key as keyof T];
        let bVal = getValue ? getValue(b, key) : b[key as keyof T];

        if (aVal == null) return 1;
        if (bVal == null) return -1;

        if (typeof aVal === 'string' && typeof bVal === 'string') {
            aVal = aVal.toLowerCase();
            bVal = bVal.toLowerCase();
        }

        let comparison = 0;
        if (aVal > bVal) {
            comparison = 1;
        } else if (aVal < bVal) {
            comparison = -1;
        }

        return direction === 'desc' ? (comparison * -1) : comparison;
    });
}