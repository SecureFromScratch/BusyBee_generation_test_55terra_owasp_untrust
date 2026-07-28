let entitlementCatalog = [];

document.addEventListener("DOMContentLoaded", () => {
    const searchButton = document.getElementById("searchButton");
    const userSearch = document.getElementById("userSearch");

    searchButton.addEventListener("click", searchUsers);
    userSearch.addEventListener("keydown", event => {
        if (event.key === "Enter") {
            searchUsers();
        }
    });

    loadCatalog()
        .then(searchUsers)
        .catch(error => {
            console.error("Failed to load admin page:", error);
            setStatus("Could not load admin tools.");
        });
});

async function loadCatalog() {
    const response = await fetch("/admin/entitlements");
    if (!response.ok) {
        throw new Error(`Error: ${response.status}`);
    }

    const catalog = await response.json();
    entitlementCatalog = catalog.entitlements || [];
}

async function searchUsers() {
    const query = document.getElementById("userSearch").value.trim();
    setStatus("Searching...");
    try {
        const response = await fetch(`/admin/users?query=${encodeURIComponent(query)}`);
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }

        const users = await response.json();
        renderUsers(users);
        setStatus(users.length === 0 ? "No users found." : "");
    } catch (error) {
        console.error("Failed to search users:", error);
        setStatus("Could not search users.");
    }
}

function renderUsers(users) {
    const container = document.getElementById("users");
    container.innerHTML = "";
    users.forEach(user => {
        container.appendChild(createUserRow(user));
    });
}

function createUserRow(user) {
    const row = document.createElement("div");
    row.className = "user-row";

    const identity = document.createElement("div");
    identity.className = "user-identity";
    const username = document.createElement("span");
    username.className = "username";
    username.textContent = user.username;
    identity.appendChild(username);
    if (user.admin) {
        const badge = document.createElement("span");
        badge.className = "admin-badge";
        badge.textContent = "Admin";
        identity.appendChild(badge);
    }
    row.appendChild(identity);

    const entitlementList = document.createElement("div");
    entitlementList.className = "entitlements";
    entitlementCatalog.forEach(entitlement => {
        entitlementList.appendChild(createEntitlementOption(user, entitlement));
    });
    row.appendChild(entitlementList);

    const save = document.createElement("button");
    save.type = "button";
    save.textContent = "Save";
    save.addEventListener("click", () => saveEntitlements(user.username, row, save));
    row.appendChild(save);

    return row;
}

function createEntitlementOption(user, entitlement) {
    const label = document.createElement("label");
    label.className = "entitlement-option";

    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.value = entitlement;
    checkbox.checked = (user.entitlements || []).includes(entitlement);
    label.appendChild(checkbox);

    const text = document.createElement("span");
    text.textContent = entitlement;
    label.appendChild(text);

    return label;
}

async function saveEntitlements(username, row, button) {
    const entitlements = Array.from(row.querySelectorAll(".entitlement-option input"))
        .filter(input => input.checked)
        .map(input => input.value);

    button.disabled = true;
    button.textContent = "Saving";
    try {
        const response = await sendPost("/admin/user-entitlements", {
            username,
            entitlements
        });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }

        const updated = await response.json();
        row.replaceWith(createUserRow(updated));
        setStatus("Saved.");
    } catch (error) {
        console.error("Failed to save entitlements:", error);
        setStatus("Could not save entitlements.");
        button.disabled = false;
        button.textContent = "Save";
    }
}

function setStatus(message) {
    document.getElementById("status").textContent = message;
}
