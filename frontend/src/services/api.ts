export class ApiError extends Error{

    status: number

    constructor(message: string, status: number){
        super(message)
        this.status= status
    }
}

export async function apiRequest<T>(
    url: string,
    method: string = 'GET',
    body?: unknown,
    token?: string
): Promise<T>{

    const headers: Record<string, string>= {
        'Content-Type': 'application/json'
    }

    if(token){
        headers.Authorization= `Bearer ${token}`;
    }

    const response= await fetch(url, {
        method: method,
        headers: headers,
        body: body? JSON.stringify(body) : undefined
    });

    const data= await response.json().catch(() => null);

    if(!response.ok){

        throw new ApiError(
            data?.message || 'Request failed',
            response.status
        )
    }

    return data as T
}