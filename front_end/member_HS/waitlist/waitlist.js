function addWaitlist() {

    const id = new URLSearchParams(window.location.search).get("id");

    const title = new URLSearchParams(window.location.search).get("Title");

    const user = JSON.parse(localStorage.getItem("user"));

    const memberID = user.id;

    document.getElementById("bookTitle").textContent = title;


}