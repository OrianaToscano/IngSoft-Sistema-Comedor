export type SortDirection = 'asc' | 'desc';

function compareValues(a: unknown, b: unknown): number {
    if (a === b) return 0;
    if (a == null) return 1;
    if (b == null) return -1;

    if (typeof a === 'string' && typeof b === 'string') {
        return a.toLowerCase().localeCompare(b.toLowerCase());
    }

    if (typeof a === 'number' && typeof b === 'number') {
        return a - b;
    }

    return String(a).localeCompare(String(b));
}

export function sortData<T>(
    data: T[] | undefined,
    key: keyof T | string,
    direction: SortDirection,
    getValue?: (item: T, key: keyof T | string) => unknown
): T[] {
    if (!data) return [];

    return [...data].sort((a, b) => {
        const aVal = getValue ? getValue(a, key) : a[key as keyof T];
        const bVal = getValue ? getValue(b, key) : b[key as keyof T];

        const comparison = compareValues(aVal, bVal);

        return direction === 'desc' ? (comparison * -1) : comparison;
    });
}