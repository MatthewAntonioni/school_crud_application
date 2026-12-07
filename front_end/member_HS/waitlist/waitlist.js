function addWaitlist() {

    const bookID = new URLSearchParams(window.location.search).get("id");

    const title = new URLSearchParams(window.location.search).get("Title");

    const user = JSON.parse(localStorage.getItem("user"));

    const memberID = user.id;

    document.getElementById("bookTitle").textContent = title;

    document.getElementById("confirm").onclick = async () => {

        try{

            const response = await fetch(`https://api.dfg-h.com/api/w_table_controller?bookID=${bookID}&memberID=${memberID}`,{

            method: "POST"

            }

        );

        if(response.ok){

            alert("added to waitlist succusess");
            window.location.href = "../library_search/index.html";

        }else{

            alert("failed to add to waitlist");
            window.location.href = "../library_search/index.html";

        }

        }  catch(error){

            alert("failed to connect to server");
            window.location.href = "../library_search/index.html";

        }

    } 

    document.getElementById("cancel").onclick = async () =>{

window.location.href = "../library_search/index.html";

};

}

addWaitlist();