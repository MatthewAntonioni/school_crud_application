const API = location.hostname.endsWith("dfg-h.com") ? "https://api.dfg-h.com" : "";

// only members can be here
const user = JSON.parse(localStorage.getItem("user"));
if (!user || user.role !== "member") {
    location.href = "../../login/index.html";
}

// red for errors, green if
function message(text, ok) {
    const m = document.getElementById("message");
    m.textContent = text;
    m.className = ok ? "ok" : "error";
}

// show the table if theres rows, otherwise show the "nothing here" line
function showOrEmpty(tableId, emptyId, count) {
    document.getElementById(tableId).hidden = count === 0;
    document.getElementById(emptyId).hidden = count > 0;
}

// my loans: split into still out and already returned
async function loadLoans() {
    const res = await fetch(API + "/api/mybooks/" + user.id + "/loans");
    if (!res.ok) throw new Error("Couldn't load your books");
    const loans = await res.json();

    const out = loans.filter(l => l.returned == null);
    const past = loans.filter(l => l.returned != null);

    // books I have right now
    const outBody = document.querySelector("#out tbody");
    outBody.innerHTML = "";
    for (const l of out) {
        const row = outBody.insertRow();
        row.insertCell().textContent = l.title;
        row.insertCell().textContent = l.dateLoaned;
        row.insertCell().textContent = l.dueDate;

        // days left, or how late it is in red
        const left = row.insertCell();
        if (l.daysLeft < 0) {
            left.textContent = (-l.daysLeft) + " days late ($" + (-l.daysLeft * 0.25).toFixed(2) + ")";
            left.className = "late";
        } else if (l.daysLeft == 0) {
            left.textContent = "due today";
        } else {
            left.textContent = l.daysLeft + " days";
        }
    }
    showOrEmpty("out", "outEmpty", out.length);

    // books I gave back
    const pastBody = document.querySelector("#past tbody");
    pastBody.innerHTML = "";
    for (const l of past) {
        const row = pastBody.insertRow();
        row.insertCell().textContent = l.title;
        row.insertCell().textContent = l.dateLoaned;
        row.insertCell().textContent = l.dueDate;
        row.insertCell().textContent = l.returned;
    }
    showOrEmpty("past", "pastEmpty", past.length);
}

// my waitlist, with a cancel button on the ones still waiting
async function loadWaitlist() {
    const res = await fetch(API + "/api/mybooks/" + user.id + "/waitlist");
    if (!res.ok) throw new Error("Couldn't load your waitlist");
    const list = await res.json();

    const body = document.querySelector("#reservations tbody");
    body.innerHTML = "";
    for (const r of list) {
        const row = body.insertRow();
        row.insertCell().textContent = r.title;
        row.insertCell().textContent = r.status;

        const cell = row.insertCell();
        if (r.status === "pending" || r.status === "approved") {
            const b = document.createElement("button");
            b.textContent = "Cancel";
            b.onclick = async () => {
                if (!confirm("Stop waiting for \"" + r.title + "\"?")) return;
                try {
                    const res = await fetch(API + "/api/mybooks/" + user.id + "/waitlist/" + r.id + "/cancel", {
                        method: "POST"
                    });
                    const answer = await res.json();
                    if (!res.ok) throw new Error(answer.error || "Something went wrong");
                    message(answer.message, true);
                    loadWaitlist();
                } catch (err) {
                    message(err.message);
                }
            };
            cell.appendChild(b);
        }
    }
    showOrEmpty("reservations", "resEmpty", list.length);
}

loadLoans().catch(err => message(err.message));
loadWaitlist().catch(err => message(err.message));