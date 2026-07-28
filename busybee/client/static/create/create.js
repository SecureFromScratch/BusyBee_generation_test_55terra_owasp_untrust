function submitTask() {
    const responsibilityElements = document.querySelectorAll(".responsibility-field");
    const responsibilities = Array.from(responsibilityElements).map(input => input.value).filter(value => value.trim());

    const taskData = {
        name: document.getElementById("name").value,
        desc: document.getElementById("desc").value,
        responsibilityOf: responsibilities
    };
    const dueDate = document.getElementById("dueDate").value;
    const dueTime = document.getElementById("dueTime").value;
    if (dueDate) {
        taskData.dueDate = dueDate;
        if (dueTime) {
            taskData.dueTime = dueTime;
        }
    }

    sendPost("/create", taskData)
    .then(response => {
        if (response.ok) {
            window.location.href = "/main/main.html";
        } else {
            alert("Failed to add task. Please try again.");
        }
    })
    .catch(error => console.error("Error:", error));
}

function cancelTask() {
    window.location.href = "/main/main.html";
}

function addResponsibilityField() {
    const container = document.getElementById("responsibilityContainer");

    const responsibilityField = document.createElement("div");
    responsibilityField.className = "responsibility-group";

    const input = document.createElement("input");
    input.type = "text";
    input.className = "responsibility-field";
    input.placeholder = "Enter responsible person";
    responsibilityField.appendChild(input);

    const removeButton = document.createElement("button");
    removeButton.type = "button";
    removeButton.textContent = "Remove";
    removeButton.onclick = () => container.removeChild(responsibilityField);
    responsibilityField.appendChild(removeButton);

    container.appendChild(responsibilityField);
}

function toggleDueTime() {
    const dueDate = document.getElementById("dueDate").value;
    const dueTimeContainer = document.getElementById("dueTimeContainer");
    //dueTimeContainer.style.display = dueDate ? "block" : "none";
    dueTimeContainer.classList.toggle("hidden", !dueDate);
}

document.getElementById('dueDate').addEventListener('change', toggleDueTime);
document.getElementById('addResponsibility').addEventListener('click', addResponsibilityField);
document.getElementById('submitTask').addEventListener('click', submitTask);
document.getElementById('cancelTask').addEventListener('click', cancelTask);
