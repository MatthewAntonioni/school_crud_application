const API = location.hostname.endsWith("dfg-h.com") ? "https://api.dfg-h.com" : "";

// only staff can be here, everyone else goes back to login
const user = JSON.parse(localStorage.getItem("user"));
if (!user || user.role !== "staff") {
    location.href = "../../login/index.html";
}

let publishers = []; // for the dropdown in each row

// red for errors, green if ok = true
function message(text, ok) {
    const m = document.getElementById("message");
    m.textContent = text;
    m.className = ok ? "ok" : "error";
}

// get stuff from the backend
async function get(path) {
    const res = await fetch(API + path);
    if (!res.ok) throw new Error("Couldn't load " + path);
    return res.json();
}

// send stuff to the backend and get the answer back
async function post(path, data) {
    const res = await fetch(API + path, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(data || {})
    });
    const body = await res.json();
    if (!res.ok) throw new Error(body.error || "Something went wrong");
    return body;
}

// make the publisher dropdown for one row
function publisherDropdown() {
    const select = document.createElement("select");
    select.appendChild(new Option("pick a publisher", ""));
    for (const p of publishers) {
        select.appendChild(new Option(p.name, p.id));
    }
    return select;
}

// load all suggestions and put one row per suggestion in the table
async function loadRequests() {
    const requests = await get("/api/requests");
    const body = document.querySelector("#requests tbody");
    body.innerHTML = "";

    // nothing to show
    document.getElementById("empty").hidden = requests.length > 0;
    document.getElementById("requests").hidden = requests.length === 0;

    for (const r of requests) {
        const row = body.insertRow();
        row.insertCell().textContent = r.title;
        row.insertCell().textContent = r.genre;
        row.insertCell().textContent = r.memberName + " (" + r.memberId + ")";
        row.insertCell().textContent = r.date;

        // publisher: if we already have the book we just add copies, no publisher needed
        const pubCell = row.insertCell();
        const pick = publisherDropdown();
        if (r.alreadyHave > 0) {
            pubCell.textContent = "already in library";
        } else {
            pubCell.appendChild(pick);
        }

        // how many copies
        const copies = document.createElement("input");
        copies.type = "number";
        copies.min = 1;
        copies.value = 1;
        row.insertCell().appendChild(copies);

        // approve + deny buttons
        const buttons = row.insertCell();

        const approve = document.createElement("button");
        approve.textContent = "Approve";
        approve.className = "approve";
        approve.onclick = async () => {
            if (r.alreadyHave == 0 && !pick.value) {
                message("Pick a publisher for \"" + r.title + "\" first");
                return;
            }
            try {
                const res = await post("/api/requests/" + r.id + "/approve", {
                    publisherId: pick.value ? Number(pick.value) : null,
                    copies: Number(copies.value)
                });
                message(res.message, true);
                loadRequests();
            } catch (err) {
                message(err.message);
            }
        };

        const deny = document.createElement("button");
        deny.textContent = "Deny";
        deny.className = "deny";
        deny.style.marginLeft = "5px";
        deny.onclick = async () => {
            if (!confirm("Deny \"" + r.title + "\"?")) return;
            try {
                const res = await post("/api/requests/" + r.id + "/deny");
                message(res.message, true);
                loadRequests();
            } catch (err) {
                message(err.message);
            }
        };

        buttons.appendChild(approve);
        buttons.appendChild(deny);
    }
}

// start: get the publishers first, then the suggestions
async function start() {
    try {
        publishers = await get("/api/publishers");
        await loadRequests();
    } catch (err) {
        message(err.message);
    }
}

start();