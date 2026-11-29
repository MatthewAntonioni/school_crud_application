function getLoan(){

    const params = new URLSearchParams(window.location.search);
    
    const id = URLSearchParams.get("id");

    const title = URLSearchParams.get("Title");

    const user = JSON.parse(localStorage.getItem("user"));

    const memberID = user.id;

    document.getElementById("bookTitle").textContent = title;

}