// it goes to the staff approval page,
//then they get a popup and go back home

const API = location.hostname.endsWith("dfg-h.com") ? "https://api.dfg-h.com" : "";

// only members can be here, everyone else goes back to login
const user = JSON.parse(localStorage.getItem("user"));
if (!user || user.role !== "member") {
    location.href = "../../login/index.html";
}

// show an error in red
function message(text) {
    const m = document.getElementById("message");
    m.textContent = text;
    m.className = "error";
}

// fill genre dropdown from the genre table
async function loadGenres() {
    const res = await fetch(API + "/api/genres");
    if (!res.ok) throw new Error("Couldn't load the genres");
    const genres = await res.json();
    const select = document.getElementById("genre");
    for (const g of genres) {
        select.appendChild(new Option(g.genre, g.genre));
    }
}

// send button
document.getElementById("suggestForm").addEventListener("submit", async e => {
    e.preventDefault(); // stops the page from reloading
    try {
        const res = await fetch(API + "/api/requests", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                memberId: user.id,
                title: document.getElementById("title").value,
                genre: document.getElementById("genre").value
            })
        });
        const body = await res.json();
        if (!res.ok) throw new Error(body.error || "Something went wrong");

        // popup then back home, no spammer
        alert(body.message);
        location.href = "../index.html";
    } catch (err) {
        message(err.message);
    }
});

loadGenres().catch(err => message(err.message));