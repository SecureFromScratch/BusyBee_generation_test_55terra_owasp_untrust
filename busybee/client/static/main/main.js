let currentUser = null;
let ocrEnabled = false;
let summaryThresholdComments = 5;
let aiSummaryAvailable = false;

document.addEventListener("DOMContentLoaded", () => {
    const menuButton = document.getElementById("menuButton");
    const menu = document.getElementById("menu");
    const adminOption = document.getElementById("adminOption");
    const settingsOption = document.getElementById("settingsOption");
    const exportOption = document.getElementById("exportOption");
    const importOption = document.getElementById("importOption");
    const logoutOption = document.getElementById("logoutOption");

    // Toggle menu visibility
    menuButton.addEventListener("click", (event) => {
        event.stopPropagation();
        menu.classList.toggle("hidden");
    });

    // Close the menu if clicking outside
    document.addEventListener("click", (event) => {
        if (!menu.contains(event.target) && event.target !== menuButton) {
            menu.classList.add("hidden");
        }
        if (!event.target.closest(".link-preview-menu")) {
            closeLinkPreviewMenus();
        }
    });

    // Export option - Calls /extra/export
    exportOption.addEventListener("click", async () => {
        try {
            const response = await fetch("/extra/export");
            if (response.ok) {
                const blob = await response.blob();
                const url = window.URL.createObjectURL(blob);
                const a = document.createElement("a");
                a.href = url;
                a.download = "tasks.ser"; // Specify the filename
                document.body.appendChild(a);
                a.click();
                a.remove();
                window.URL.revokeObjectURL(url);
            } else {
                alert("Failed to export tasks.");
            }
        } catch (error) {
            console.error("Error exporting tasks:", error);
            alert("An error occurred while exporting tasks.");
        }
        menu.classList.add("hidden");
    });

    // Import option - Redirects to import.html
    importOption.addEventListener("click", () => {
        window.location.href = "/import/import.html";
    });

    settingsOption.addEventListener("click", () => {
        menu.classList.add("hidden");
        openSettings();
    });

    adminOption.addEventListener("click", () => {
        window.location.href = "/admin/admin.html";
    });

    logoutOption.addEventListener("click", () => {
        window.location.href = "/logout";
    });

    document.getElementById('addTaskButton').addEventListener('click', redirectToCreate);
    configureSettingsPanel();
    configureCurrentUserMenu().finally(fetchTasks);
});

async function configureCurrentUserMenu() {
    try {
        const response = await fetch("/me");
        if (!response.ok) {
            return;
        }
        const me = await response.json();
        currentUser = me;
        setMenuVisibility(me);
        await loadUserSettings();
        await loadSessionAccounts();
    } catch (error) {
        console.error("Failed to load current user:", error);
    }
}

function setMenuVisibility(me) {
    const adminOption = document.getElementById("adminOption");
    const exportOption = document.getElementById("exportOption");
    const importOption = document.getElementById("importOption");
    const entitlements = me.effectiveEntitlements || [];

    ocrEnabled = entitlements.includes("OCR_ENABLED");
    adminOption.classList.toggle("hidden", !me.admin);
    exportOption.classList.toggle("hidden", !entitlements.includes("EXPORT_ENABLED"));
    importOption.classList.toggle("hidden", !entitlements.includes("IMPORT_ENABLED"));
}

async function loadSessionAccounts() {
    try {
        const response = await fetch("/session/accounts", {
            credentials: "same-origin"
        });
        if (!response.ok) {
            return;
        }

        const accounts = await response.json();
        renderAccountMenu(accounts);
    } catch (error) {
        console.error("Failed to load session accounts:", error);
    }
}

function renderAccountMenu(accounts) {
    const accountButtons = document.getElementById("accountButtons");
    accountButtons.innerHTML = "";

    accounts.forEach(account => {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "account-button";
        button.textContent = account.username;
        if (account.active) {
            button.classList.add("active-account");
            button.disabled = true;
        } else {
            button.onclick = () => switchSession(account.slot, button);
        }
        accountButtons.appendChild(button);
    });

    const addUser = document.createElement("button");
    addUser.type = "button";
    addUser.className = "add-user-button";
    addUser.textContent = "Add User";
    addUser.onclick = () => addUserSession(addUser);
    accountButtons.appendChild(addUser);
}

async function addUserSession(button) {
    button.disabled = true;
    button.textContent = "Opening login";
    try {
        const response = await sendPost("/session/add-user", {});
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        window.location.href = "/login";
    } catch (error) {
        console.error("Failed to add user session:", error);
        alert("Could not prepare another login session.");
        button.disabled = false;
        button.textContent = "Add User";
    }
}

async function switchSession(slot, button) {
    button.disabled = true;
    try {
        const response = await sendPost("/session/switch", { slot });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        window.location.reload();
    } catch (error) {
        console.error("Failed to switch user session:", error);
        alert("Could not switch to that user.");
        button.disabled = false;
    }
}

function configureSettingsPanel() {
    const overlay = document.getElementById("settingsOverlay");
    document.getElementById("closeSettingsButton").addEventListener("click", closeSettings);
    document.getElementById("replaceAiKeyButton").addEventListener("click", showAiKeyForm);
    document.getElementById("deleteAiKeyButton").addEventListener("click", deleteAiKey);
    document.getElementById("saveAiKeyButton").addEventListener("click", saveAiKey);
    document.getElementById("cancelAiKeyButton").addEventListener("click", hideAiKeyForm);
    document.getElementById("saveSummarySettingsButton").addEventListener("click", saveSummarySettings);
    document.getElementById("summaryThresholdInput").addEventListener("input", updateSummaryThresholdLabel);
    overlay.addEventListener("click", event => {
        if (event.target === overlay) {
            closeSettings();
        }
    });
}

async function openSettings() {
    document.getElementById("settingsOverlay").classList.remove("hidden");
    hideAiKeyForm();
    await loadUserSettings();
}

function closeSettings() {
    document.getElementById("settingsOverlay").classList.add("hidden");
    hideAiKeyForm();
}

async function loadUserSettings() {
    try {
        const response = await fetch("/user/settings", {
            credentials: "same-origin"
        });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }

        const settings = await response.json();
        applyUserSettings(settings);
    } catch (error) {
        console.error("Failed to load user settings:", error);
    }
}

function applyUserSettings(settings) {
    summaryThresholdComments = settings.summaryThresholdComments || 5;
    const thresholdInput = document.getElementById("summaryThresholdInput");
    thresholdInput.value = String(summaryThresholdComments);
    updateSummaryThresholdLabel();
    applyAiCredentialStatus(settings.aiCredential);
}

async function loadAiCredentialStatus() {
    try {
        const response = await fetch("/ai/credential", {
            credentials: "same-origin"
        });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }

        const credential = await response.json();
        applyAiCredentialStatus(credential);
    } catch (error) {
        console.error("Failed to load AI credential status:", error);
        document.getElementById("aiCredentialStatus").textContent = "Could not load API key status.";
    }
}

function applyAiCredentialStatus(credential) {
    const status = document.getElementById("aiCredentialStatus");
    const replaceButton = document.getElementById("replaceAiKeyButton");
    const deleteButton = document.getElementById("deleteAiKeyButton");
    const providerInput = document.getElementById("aiProviderInput");
    deleteButton.classList.add("hidden");

    aiSummaryAvailable = credential && credential.selection !== "UNAVAILABLE";
    if (credential && credential.providerType) {
        providerInput.value = credential.providerType;
    }
    if (credential && credential.personalCredentialConfigured) {
        status.textContent = `${providerLabel(credential.providerType)} configured, ending in ${credential.personalCredentialSuffix}`;
        replaceButton.textContent = "Replace API key";
        deleteButton.classList.remove("hidden");
    } else {
        status.textContent = "Not configured";
        replaceButton.textContent = "Add API key";
    }
}

function updateSummaryThresholdLabel() {
    const thresholdInput = document.getElementById("summaryThresholdInput");
    document.getElementById("summaryThresholdValue").textContent = thresholdInput.value;
}

async function saveSummarySettings() {
    const button = document.getElementById("saveSummarySettingsButton");
    const thresholdInput = document.getElementById("summaryThresholdInput");
    button.disabled = true;
    button.textContent = "Saving";
    try {
        const response = await sendPut("/user/settings", {
            summaryThresholdComments: Number(thresholdInput.value)
        });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        const settings = await response.json();
        applyUserSettings(settings);
        fetchTasks();
    } catch (error) {
        console.error("Failed to save summary settings:", error);
        alert("Could not save summary settings.");
    } finally {
        button.disabled = false;
        button.textContent = "Save summary setting";
    }
}

function showAiKeyForm() {
    const form = document.getElementById("aiKeyForm");
    const input = document.getElementById("aiKeyInput");
    input.value = "";
    input.placeholder = "API key";
    form.classList.remove("hidden");
    input.focus();
}

function hideAiKeyForm() {
    const form = document.getElementById("aiKeyForm");
    const input = document.getElementById("aiKeyInput");
    input.value = "";
    form.classList.add("hidden");
}

async function saveAiKey() {
    const button = document.getElementById("saveAiKeyButton");
    const input = document.getElementById("aiKeyInput");
    const provider = document.getElementById("aiProviderInput");
    button.disabled = true;
    button.textContent = "Saving";
    try {
        const response = await sendPut("/ai/credential", {
            provider: provider.value,
            apiKey: input.value
        });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        hideAiKeyForm();
        await loadAiCredentialStatus();
        fetchTasks();
    } catch (error) {
        console.error("Failed to save AI key:", error);
        alert("Could not save the API key.");
    } finally {
        button.disabled = false;
        button.textContent = "Save";
    }
}

function providerLabel(provider) {
    switch (provider) {
        case "GEMINI_FLASH":
            return "Gemini Flash";
        case "GPT_5_NANO":
            return "GPT-5 Nano";
        default:
            return "AI provider";
    }
}

async function deleteAiKey() {
    const button = document.getElementById("deleteAiKeyButton");
    button.disabled = true;
    button.textContent = "Deleting";
    try {
        const response = await sendDelete("/ai/credential");
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        await loadAiCredentialStatus();
        fetchTasks();
    } catch (error) {
        console.error("Failed to delete AI key:", error);
        alert("Could not delete the API key.");
    } finally {
        button.disabled = false;
        button.textContent = "Delete API key";
    }
}

async function fetchTasks() {
	try {
		const response = await fetch(`${baseUrl}/tasks`);
		if (!response.ok) throw new Error(`Error: ${response.status}`);
		
		const tasks = await response.json();
		displayTasks(tasks);
	} catch (error) {
		console.error('Failed to fetch tasks:', error);
	}
}

async function markTaskAsDone(taskId, checkbox) {
	try {
		const response = await sendPost("/done", { taskid: taskId });
		if (response.ok) {
			checkbox.checked = true;
			checkbox.readOnly = true;
		} else {
			throw new Error(`Error: ${response.status}`);
		}
	} catch (error) {
		console.error('Failed to mark task as done:', error);
		checkbox.checked = false; // Uncheck if the request fails
	}
}

function getDueDateClass(task) {
	const dueDate = new Date(task.dueDate);
	const today = new Date();
	const timeDiff = dueDate - today;
	const daysDiff = Math.ceil(timeDiff / (1000 * 60 * 60 * 24));

	if (daysDiff < 0) {
		return "overdue-summary";
	} else if (daysDiff === 0) {
		return "due-today-summary";
	} else if (daysDiff === 1) {
		return "due-tomorrow-summary";
	} else if (daysDiff <= 7) {
		return "due-in-7-days-summary";
	} else if (daysDiff <= 10) {
		return "due-in-10-days-summary";
	}
	return "";
}

function displayTasks(tasks) {
	const container = document.getElementById("tasks-container");
	container.innerHTML = "";  // Clear any existing content

	tasks.forEach(task => {
		const taskElement = document.createElement("details");
		taskElement.className = "task";

		// Create the summary element and append checkbox and name
		const summaryClass = task.dueDate ? getDueDateClass(task) : '';
		const summaryElement = document.createElement("summary");
		summaryElement.className = `task-header ${summaryClass}`;

		const label = createTaskHeader(task);
		summaryElement.appendChild(label);
        const dueDateSpan = document.createElement("span");
        dueDateSpan.textContent = task.dueDate ? `${task.dueDate} ${task.dueTime ? 'at ' + task.dueTime : ''}` : '';
		summaryElement.appendChild(dueDateSpan);
        const summaryTeaser = createCollapsedSummaryTeaser(task.commentSummary);
        if (summaryTeaser) {
            summaryElement.appendChild(summaryTeaser);
        }

		// Append summary and details to task element
		taskElement.appendChild(summaryElement);

		const detailsElement = createDetails(task);
		taskElement.appendChild(detailsElement);

		container.appendChild(taskElement);
	});
}

function createTaskHeader(task) {
    const label = document.createElement("h2");

    const checkbox = createDoneCheckbox(task);
    label.appendChild(checkbox);

    const taskName = document.createElement("span");
    taskName.textContent = task.name;
    label.appendChild(taskName);
    const summaryButton = createSummaryButton(task);
    if (summaryButton) {
        label.appendChild(summaryButton);
    }

    //const expandButton = createTaskExpandButton(task);
    //label.appendChild(expandButton);

    return label;
}

function createCollapsedSummaryTeaser(summary) {
    if (!summary) {
        return null;
    }

    const teaser = document.createElement("div");
    teaser.className = "summary-teaser";

    const text = document.createElement("span");
    text.className = "summary-teaser-text";
    text.textContent = summary.summary;
    teaser.appendChild(text);

    const readMore = document.createElement("button");
    readMore.type = "button";
    readMore.className = "summary-read-more";
    readMore.textContent = "Read more";
    readMore.onclick = event => {
        event.preventDefault();
        event.stopPropagation();
        const taskElement = readMore.closest("details");
        if (taskElement) {
            taskElement.open = true;
        }
    };
    teaser.appendChild(readMore);

    return teaser;
}

function createSummaryButton(task) {
    if (!summaryAvailableForTask(task)) {
        return null;
    }

    const button = document.createElement("button");
    button.type = "button";
    button.className = "summary-action";
    button.textContent = task.commentSummary ? "Resummarize" : "Summarize";
    button.onclick = event => {
        event.preventDefault();
        event.stopPropagation();
        summarizeTask(task.taskid, button);
    };
    return button;
}

function summaryAvailableForTask(task) {
    return aiSummaryAvailable && nonImageCommentCount(task) >= summaryThresholdComments;
}

function nonImageCommentCount(task) {
    return (task.comments || []).filter(comment => !comment.image).length;
}

async function summarizeTask(taskId, button) {
    button.disabled = true;
    button.textContent = "Summarizing";
    try {
        const response = await sendPost("/ai/task/comment-summary", {
            taskid: taskId
        });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        fetchTasks();
    } catch (error) {
        console.error("Failed to summarize task comments:", error);
        alert("Could not summarize this task.");
        button.disabled = false;
        button.textContent = "Summarize";
    }
}

/*function createTaskExpandButton(task) {
    const expandButton = document.createElement('button');
    expandButton.classList.add('expand-button');
    expandButton.textContent = "⤢"
    expandButton.title = 'Expand'; // Tooltip for better accessibility

    // Adding a glyph or icon
    //const expandIcon = document.createElement('i');
    //expandIcon.classList.add('fas', 'fa-expand'); // Using Font Awesome as an example
    //expandButton.appendChild(expandIcon);

    // Add click event to navigate to the Task page
    expandButton.addEventListener('click', () => {
        const taskId = encodeURIComponent(task.taskid); // Ensuring taskid is safely encoded
        window.location.href = `/task/task.html?taskid=${taskId}`;
    });

    // Append the button to the header
    return expandButton;
}*/

function createDoneCheckbox(task) {
    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.checked = task.done;
    checkbox.readOnly = task.done;
    checkbox.onclick = (event) => {
        //event.stopPropagation(); // Prevent triggering the <summary> toggle
        if (!checkbox.readOnly) {
            markTaskAsDone(task.taskid, checkbox);
        }
    };
    return checkbox;
}

function createDetails(task) {
    const detailsElement = document.createElement("div");
    detailsElement.className = "task-details";

    detailsElement.appendChild(createMetadataLine("Created by", task.createdBy));
    detailsElement.appendChild(createMetadataLine("Assigned to", task.responsibilityOf.join(", ")));
    detailsElement.appendChild(createMetadataLine("Created on", task.creationDatetime));
    detailsElement.appendChild(createMetadataLine("Status", task.done ? "Done" : "Pending"));

    const descriptionLabel = document.createElement("p");
    descriptionLabel.textContent = "Description:";
    detailsElement.appendChild(descriptionLabel);

    const descriptionElement = document.createElement("div");
    descriptionElement.className = "linked-text";
    appendTextWithPreviewActions(descriptionElement, task.desc, {
        kind: "task",
        id: task.taskid,
        previews: task.linkPreviews || []
    });
    detailsElement.appendChild(descriptionElement);
    detailsElement.appendChild(createPreviewCards(task.linkPreviews || [], {
        kind: "task",
        id: task.taskid
    }));

    if (task.commentSummary) {
        detailsElement.appendChild(createSummaryCard(task.commentSummary));
    }

    if (task.comments) {
        const commentsContainer = createComments(task.taskid, task.comments);
        detailsElement.appendChild(commentsContainer);
    }

    const addCommentForm = createCommentForm(task.taskid);
    detailsElement.appendChild(addCommentForm);

    return detailsElement;
}

function createSummaryCard(summary) {
    const card = document.createElement("div");
    card.className = "summary-card";
    if (summary.stale) {
        card.classList.add("stale-summary");
    }

    const title = document.createElement("strong");
    title.textContent = summary.stale ? "Summary is stale" : "Summary";
    card.appendChild(title);

    const text = document.createElement("span");
    text.textContent = summary.summary;
    card.appendChild(text);

    return card;
}

function createMetadataLine(label, value) {
    const line = document.createElement("p");
    line.textContent = `${label}: ${value}`;
    return line;
}

function createComments(taskid, comments) {
    const commentsContainer = document.createElement("div");
    commentsContainer.className = "comments";

    comments.forEach(comment => {
        const commentElement = document.createElement("div");
        commentElement.className = "comment";
        commentElement.style.paddingLeft = `${(comment.indent || 0) * 20}px`;

        if (comment.image) {
            const imageContainer = document.createElement("span");
            imageContainer.className = "comment-image-tools";

            const img = document.createElement("img");
            img.src = `${baseUrl}/image?img=${comment.image}`;
            img.alt = comment.imageFilename || "Comment image";
            imageContainer.appendChild(img);

            const imageFilename = document.createElement("span");
            imageFilename.className = "comment-image-filename";
            imageFilename.textContent = comment.imageFilename || "Image attachment";
            imageContainer.appendChild(imageFilename);

            if (ocrEnabled) {
                const ocrButton = document.createElement("button");
                ocrButton.type = "button";
                ocrButton.className = "ocr-action";
                ocrButton.textContent = "Convert to text";
                ocrButton.onclick = () => showOcrParameters(commentElement, comment.image, ocrButton);
                imageContainer.appendChild(ocrButton);
            }

            commentElement.appendChild(imageContainer);
        }

        const textElement = document.createElement("span");
        textElement.className = "text";
        textElement.appendChild(document.createTextNode(`${comment.createdBy}: `));
        appendTextWithPreviewActions(textElement, comment.text, {
            kind: "comment",
            id: comment.commentid,
            previews: comment.linkPreviews || []
        });
        commentElement.appendChild(textElement);
        commentElement.appendChild(createPreviewCards(comment.linkPreviews || [], {
            kind: "comment",
            id: comment.commentid
        }));

        if (comment.attachment) {
            const attachmentFilename = comment.attachmentFilename || "Download attachment";
            const attachmentFilenameForType = attachmentFilename.toLowerCase();
            const attachmentIcon = document.createElement("img");
            attachmentIcon.classList.add("attachment-type-img")
            if (attachmentFilenameForType.endsWith(".pdf")) {
                attachmentIcon.src = "/pdf-icon.png";
                attachmentIcon.alt = "Pdf";
            }
            else if (attachmentFilenameForType.endsWith(".docx") || attachmentFilenameForType.endsWith(".doc")) {
                attachmentIcon.src = "/doc-icon.jpg";
                attachmentIcon.alt = "Word Doc";
            }
            else {
                attachmentIcon.src = "/other-icon.jpg";
                attachmentIcon.alt = "Unknown document type";
            }
            const attachmentLink = document.createElement("a");
            attachmentLink.href = `${baseUrl}/attachment?file=${comment.attachment}`;
            attachmentLink.textContent = attachmentFilename;
            attachmentLink.className = "attachment";

            commentElement.appendChild(attachmentIcon);
            commentElement.appendChild(attachmentLink);
        }

        // Display createdOn date at the bottom right
        const createdOnElement = document.createElement("span");
        createdOnElement.className = "created-on";
        createdOnElement.textContent = comment.createdOn;
        commentElement.appendChild(createdOnElement);

        // Reply button
        const replyButton = document.createElement("button");
        replyButton.textContent = "↩"; // Unicode reply symbol
        replyButton.className = "reply-button";
        console.log(comment)
        replyButton.onclick = () => toggleReplyForm(commentElement, taskid, comment.commentid);
        commentElement.appendChild(replyButton);

        commentsContainer.appendChild(commentElement);
    });

    return commentsContainer;
}

function appendTextWithPreviewActions(container, text, owner) {
    const urls = findUrls(text);
    if (urls.length === 0) {
        container.appendChild(document.createTextNode(text));
        return;
    }

    let cursor = 0;
    urls.forEach(match => {
        if (match.index > cursor) {
            container.appendChild(document.createTextNode(text.slice(cursor, match.index)));
        }

        const link = document.createElement("a");
        link.href = match.fetchUrl;
        link.textContent = match.displayUrl;
        link.rel = "noreferrer";
        link.target = "_blank";
        container.appendChild(link);

        if (!hasPreview(owner.previews, match.fetchUrl)) {
            const button = document.createElement("button");
            button.type = "button";
            button.className = "link-preview-action";
            button.textContent = "Generate preview";
            button.onclick = () => generateLinkPreview(owner.kind, owner.id, match.fetchUrl, button);
            container.appendChild(button);
        }

        cursor = match.index + match.rawLength;
    });

    if (cursor < text.length) {
        container.appendChild(document.createTextNode(text.slice(cursor)));
    }
}

function findUrls(text) {
    const urlPattern = /(?:https?:\/\/[^\s<>"']+)|(?:\b(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,}(?:\/[^\s<>"']*)?)/gi;
    const matches = [];
    let match;
    while ((match = urlPattern.exec(text)) !== null) {
        const displayUrl = trimUrl(match[0]);
        const fetchUrl = normalizePreviewUrl(displayUrl);
        matches.push({
            displayUrl,
            fetchUrl,
            index: match.index,
            rawLength: match[0].length
        });
    }
    return matches;
}

function trimUrl(url) {
    return url.replace(/[),.;!?]+$/g, "");
}

function normalizePreviewUrl(url) {
    if (/^https?:\/\//i.test(url)) {
        return url;
    }
    return `https://${url}`;
}

function hasPreview(previews, url) {
    return previews.some(preview => preview.url === url);
}

function createPreviewCards(previews, owner) {
    const container = document.createElement("div");
    container.className = "link-preview-list";
    previews.forEach(preview => {
        const wrapper = document.createElement("div");
        wrapper.className = "link-preview-wrapper";

        const card = document.createElement("a");
        card.className = "link-preview-card";
        card.href = preview.url;
        card.target = "_blank";
        card.rel = "noreferrer";

        if (preview.image) {
            const image = document.createElement("img");
            image.src = preview.image;
            image.alt = "";
            card.appendChild(image);
        }

        const body = document.createElement("span");
        body.className = "link-preview-body";

        const title = document.createElement("strong");
        title.textContent = preview.title || preview.url;
        body.appendChild(title);

        if (preview.description) {
            const description = document.createElement("span");
            description.textContent = preview.description;
            body.appendChild(description);
        }

        const url = document.createElement("small");
        url.textContent = preview.url;
        body.appendChild(url);

        card.appendChild(body);
        wrapper.appendChild(card);
        wrapper.appendChild(createPreviewMenu(owner, preview));
        container.appendChild(wrapper);
    });
    return container;
}

function createPreviewMenu(owner, preview) {
    const menuContainer = document.createElement("span");
    menuContainer.className = "link-preview-menu";

    const button = document.createElement("button");
    button.type = "button";
    button.className = "link-preview-menu-button";
    button.textContent = "...";
    button.onclick = event => {
        event.stopPropagation();
        closeLinkPreviewMenus(menuContainer);
        menuContainer.classList.toggle("open");
    };
    menuContainer.appendChild(button);

    const menu = document.createElement("span");
    menu.className = "link-preview-menu-options";

    const refresh = document.createElement("button");
    refresh.type = "button";
    refresh.textContent = "Refresh";
    refresh.onclick = event => {
        event.stopPropagation();
        refreshLinkPreview(owner.kind, owner.id, preview.url, refresh);
    };
    menu.appendChild(refresh);

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.textContent = "🗑 Delete";
    deleteButton.onclick = event => {
        event.stopPropagation();
        deleteLinkPreview(owner.kind, owner.id, preview.url, deleteButton);
    };
    menu.appendChild(deleteButton);

    menuContainer.appendChild(menu);
    return menuContainer;
}

function closeLinkPreviewMenus(exceptMenu = null) {
    document.querySelectorAll(".link-preview-menu.open").forEach(menu => {
        if (menu !== exceptMenu) {
            menu.classList.remove("open");
        }
    });
}

function showOcrParameters(commentElement, imageId, button) {
    const existing = commentElement.querySelector(".ocr-parameters");
    if (existing) {
        existing.remove();
        return;
    }

    const panel = document.createElement("div");
    panel.className = "ocr-parameters";

    const languageLabel = document.createElement("label");
    languageLabel.textContent = "Language";
    const language = document.createElement("select");
    language.appendChild(option("eng", "Eng"));
    language.appendChild(option("heb", "Heb"));
    language.appendChild(option("eng+heb", "Eng+Heb"));
    languageLabel.appendChild(language);
    panel.appendChild(languageLabel);

    const layoutLabel = document.createElement("label");
    layoutLabel.textContent = "Text layout";
    const textLayout = document.createElement("select");
    textLayout.appendChild(option("3", "3 - Fully automatic page segmentation; default"));
    textLayout.appendChild(option("4", "4 - Single column with variable text sizes"));
    textLayout.appendChild(option("6", "6 - One uniform block of text"));
    textLayout.appendChild(option("7", "7 - One text line"));
    textLayout.appendChild(option("8", "8 - One word"));
    textLayout.appendChild(option("11", "11 - Sparse text scattered around the image"));
    textLayout.appendChild(option("12", "12 - Sparse text with orientation detection"));
    textLayout.appendChild(option("13", "13 - Raw single line"));
    layoutLabel.appendChild(textLayout);
    panel.appendChild(layoutLabel);

    const actions = document.createElement("span");
    actions.className = "ocr-parameter-actions";

    const convert = document.createElement("button");
    convert.type = "button";
    convert.textContent = "Convert";
    convert.onclick = () => runOcr(commentElement, imageId, language.value, textLayout.value, convert);
    actions.appendChild(convert);

    const cancel = document.createElement("button");
    cancel.type = "button";
    cancel.className = "secondary-action";
    cancel.textContent = "Cancel";
    cancel.onclick = () => panel.remove();
    actions.appendChild(cancel);

    panel.appendChild(actions);
    button.insertAdjacentElement("afterend", panel);
}

function option(value, text) {
    const item = document.createElement("option");
    item.value = value;
    item.textContent = text;
    return item;
}

async function runOcr(commentElement, imageId, language, textLayout, button) {
    button.disabled = true;
    button.textContent = "Converting";
    try {
        const response = await sendPost("/ocr/image", {
            image: imageId,
            language,
            textLayout: Number(textLayout)
        });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }

        const draft = await response.json();
        commentElement.querySelector(".ocr-parameters")?.remove();
        showOcrDraft(commentElement, draft);
    } catch (error) {
        console.error("Failed to run OCR:", error);
        alert("Could not convert that image to text.");
        button.disabled = false;
        button.textContent = "Convert";
    }
}

function showOcrDraft(commentElement, draft) {
    commentElement.querySelector(".ocr-draft")?.remove();

    const panel = document.createElement("div");
    panel.className = "ocr-draft";

    const titleLabel = document.createElement("label");
    titleLabel.textContent = "Task title";
    const title = document.createElement("input");
    title.type = "text";
    title.maxLength = 200;
    title.value = draft.title || "";
    titleLabel.appendChild(title);
    panel.appendChild(titleLabel);

    const descriptionLabel = document.createElement("label");
    descriptionLabel.textContent = "Description";
    const description = document.createElement("textarea");
    description.maxLength = 10000;
    description.rows = 5;
    description.value = draft.description || draft.rawText || "";
    descriptionLabel.appendChild(description);
    panel.appendChild(descriptionLabel);

    const actions = document.createElement("span");
    actions.className = "ocr-draft-actions";

    const save = document.createElement("button");
    save.type = "button";
    save.textContent = "Save task";
    save.onclick = () => saveOcrDraft(title, description, save);
    actions.appendChild(save);

    const cancel = document.createElement("button");
    cancel.type = "button";
    cancel.className = "secondary-action";
    cancel.textContent = "Cancel";
    cancel.onclick = () => panel.remove();
    actions.appendChild(cancel);

    panel.appendChild(actions);
    commentElement.appendChild(panel);
}

async function saveOcrDraft(title, description, button) {
    button.disabled = true;
    button.textContent = "Saving";
    try {
        const response = await sendPost("/create", {
            name: title.value,
            desc: description.value,
            responsibilityOf: []
        });
        if (!response.ok) {
            throw new Error(`Error: ${response.status}`);
        }
        fetchTasks();
    } catch (error) {
        console.error("Failed to save OCR task draft:", error);
        alert("Could not save the OCR task draft.");
        button.disabled = false;
        button.textContent = "Save task";
    }
}

async function generateLinkPreview(kind, id, url, button) {
    button.disabled = true;
    button.textContent = "Generating...";

    try {
        await sendLinkPreviewRequest(kind, id, url, "");
        fetchTasks();
    } catch (error) {
        console.error("Failed to generate link preview:", error);
        alert("Could not generate a preview for that link.");
        button.disabled = false;
        button.textContent = "Generate preview";
    }
}

async function refreshLinkPreview(kind, id, url, button) {
    button.disabled = true;
    button.textContent = "Refreshing";

    try {
        await sendLinkPreviewRequest(kind, id, url, "");
        fetchTasks();
    } catch (error) {
        console.error("Failed to refresh link preview:", error);
        alert("Could not refresh that preview.");
        button.disabled = false;
        button.textContent = "Refresh";
    }
}

async function deleteLinkPreview(kind, id, url, button) {
    button.disabled = true;
    button.textContent = "Deleting";

    try {
        await sendLinkPreviewRequest(kind, id, url, "/delete");
        fetchTasks();
    } catch (error) {
        console.error("Failed to delete link preview:", error);
        alert("Could not delete that preview.");
        button.disabled = false;
        button.textContent = "🗑 Delete";
    }
}

async function sendLinkPreviewRequest(kind, id, url, suffix) {
    const path = kind === "task"
        ? `/link-preview/task${suffix}`
        : `/link-preview/comment${suffix}`;
    const payload = kind === "task"
        ? { taskid: id, url }
        : { commentid: id, url };
    const response = await sendPost(path, payload);
    if (!response.ok) {
        throw new Error(`Error: ${response.status}`);
    }
    return response;
}

function createCommentForm(taskId, commentId = null) {
    //console.log(taskId)
    //console.log(commentId)
    const form = document.createElement("div");
    form.className = "comment-form";

    const textBox = document.createElement("input");
    textBox.type = "text";
    textBox.placeholder = "Write a comment...";
    form.appendChild(textBox);

    const fileInput = document.createElement("input");
    fileInput.type = "file";
    form.appendChild(fileInput);

    const addButton = document.createElement("button");
    addButton.textContent = "Add";
    addButton.onclick = () => submitComment(taskId, textBox, fileInput, commentId);
    form.appendChild(addButton);

    return form;
}

function toggleReplyForm(commentElement, taskId, commentId) {
    // Check if reply form already exists
    const existingForm = commentElement.querySelector(".comment-form");
    if (existingForm) {
        existingForm.remove();
    } else {
        const replyForm = createCommentForm(taskId, commentId);
        commentElement.appendChild(replyForm);
    }
}

async function submitComment(taskId, textBox, fileInput, parentCommentId = null) {
    const formData = new FormData();

    // Create the JSON object for comment fields
    const commentFields = {
        text: textBox.value,
        taskid: taskId,       // Lowercase "taskid"
        commentid: parentCommentId // Lowercase "commentid"
    };

    // Add the JSON part with explicit Content-Type
    const blob = new Blob([JSON.stringify(commentFields)], { type: 'application/json' });
    formData.append("commentFields", blob);

    if (fileInput.files[0]) {
        formData.append("file", fileInput.files[0]);
    }

    try {
        const response = await sendPost("/comment", formData);

        if (response.ok) {
            textBox.value = ""; // Clear text box
            fileInput.value = ""; // Clear file input
            fetchTasks(); // Refresh tasks to show the new comment
        } else {
            throw new Error(`Error: ${response.status}`);
        }
    } catch (error) {
        console.error("Failed to submit comment:", error);
        alert("An error occurred while submitting the comment.");
    }
}

function redirectToCreate() {
	window.location.href = "/create/create.html";
}
