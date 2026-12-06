const API = location.hostname.endsWith("dfg-h.com") ? "https://api.dfg-h.com" : "";

// only staff can be here, everyone else goes back to login
const user = JSON.parse(localStorage.getItem("user"));
if (!user || user.role !== "staff") {
    location.href = "../../login/index.html";
}

// red for errors, green if ok = true
function message(text, ok) {
    const m = document.getElementById("message");
    m.textContent = text;
    m.className = ok ? "ok" : "error";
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

// make a button that runs "onClick" when pressed
function makeButton(label, onClick) {
    const b = document.createElement("button");
    b.textContent = label;
    b.onclick = onClick;
    return b;
}

// load every book that is out and put one row per loan in the table
async function loadLoans() {
    const res = await fetch(API + "/api/loans/out");
    if (!res.ok) throw new Error("Couldn't load the loans");
    const loans = await res.json();

    const body = document.querySelector("#loans tbody");
    body.innerHTML = "";

    // nothing out
    document.getElementById("empty").hidden = loans.length > 0;
    document.getElementById("loans").hidden = loans.length === 0;

    for (const l of loans) {
        const row = body.insertRow();
        row.insertCell().textContent = l.title;
        row.insertCell().textContent = l.memberName + " (" + l.memberId + ")";
        row.insertCell().textContent = l.dateLoaned;
        row.insertCell().textContent = l.dueDate;

        // days late in red, or "-" if its not late
        const late = row.insertCell();
        if (l.daysLate > 0) {
            late.textContent = l.daysLate + (l.fined > 0 ? " (fined)" : "");
            late.className = "late";
        } else {
            late.textContent = "-";
        }

        const buttons = row.insertCell();

        // book came back
        buttons.appendChild(makeButton("Mark returned", async () => {
            if (!confirm("Mark \"" + l.title + "\" as returned?")) return;
            try {
                const r = await post("/api/loans/" + l.id + "/return");
                message(r.message + ": " + l.title, true);
                loadLoans();
            } catch (err) {
                message(err.message);
            }
        }));

        // fine button only for late books with no fine yet
        if (l.daysLate > 0 && l.fined == 0) {
            const amount = (l.daysLate * 0.25).toFixed(2);
            buttons.appendChild(makeButton("Fine $" + amount, async () => {
                if (!confirm("Fine " + l.memberName + " $" + amount + " for \"" + l.title + "\"?")) return;
                try {
                    const r = await post("/api/loans/" + l.id + "/fine", {staffId: Number(user.id)});
                    message(r.message, true);
                    loadLoans();
                } catch (err) {
                    message(err.message);
                }
            }));
        }
    }
}

loadLoans().catch(err => message(err.message));