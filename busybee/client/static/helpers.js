const baseUrl = "";
let csrfToken = null;
let csrfHeaderName = "X-XSRF-TOKEN";

// Helper function to retrieve a cookie by name
function getCookie(name) {
	const value = `; ${document.cookie}`;
	const parts = value.split(`; ${name}=`);
	if (parts.length === 2) return decodeURIComponent(parts.pop().split(';').shift());
}

async function ensureCsrfToken() {
    const cookieToken = getCookie("XSRF-TOKEN");
    if (cookieToken) {
        csrfToken = cookieToken;
        return csrfToken;
    }

    const response = await fetch(`${baseUrl}/gencsrftoken`, {
        credentials: "same-origin"
    });
    if (!response.ok) {
        throw new Error(`Failed to load CSRF token: ${response.status}`);
    }

    const data = await response.json();
    csrfToken = data.token;
    csrfHeaderName = data.headerName;
    return csrfToken;
}

async function refreshCsrfToken() {
    csrfToken = null;
    const response = await fetch(`${baseUrl}/gencsrftoken`, {
        credentials: "same-origin"
    });
    if (!response.ok) {
        throw new Error(`Failed to refresh CSRF token: ${response.status}`);
    }

    const data = await response.json();
    csrfToken = data.token;
    csrfHeaderName = data.headerName;
    return csrfToken;
}

async function sendPost(path, jsonOrFormData) {
    return sendWithBody("POST", path, jsonOrFormData);
}

async function sendPut(path, jsonOrFormData) {
    return sendWithBody("PUT", path, jsonOrFormData);
}

async function sendDelete(path) {
    return sendWithBody("DELETE", path, {});
}

async function sendWithBody(method, path, jsonOrFormData) {
    await ensureCsrfToken();

    const body = jsonOrFormData instanceof FormData
        ? jsonOrFormData
        : JSON.stringify(jsonOrFormData);

    const isFormData = body instanceof FormData;
    const headers = {
        [csrfHeaderName]: csrfToken
    };
    if (!isFormData) {
        headers["Content-Type"] = "application/json";
    }

    let response = await fetch(`${baseUrl}${path}`, {
        method: method,
        headers: headers,
        body: body,
        credentials: "same-origin"
    });

    if (response.status === 403) {
        await refreshCsrfToken();
        const retryHeaders = {
            [csrfHeaderName]: csrfToken
        };
        if (!isFormData) {
            retryHeaders["Content-Type"] = "application/json";
        }
        response = await fetch(`${baseUrl}${path}`, {
            method: method,
            headers: retryHeaders,
            body: body,
            credentials: "same-origin"
        });
    }

    return response;
}
