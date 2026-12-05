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

        }else{

            alert("failed to add to waitlist");

        }

        }  catch(error){

            alert("failed to connect to server");

        }

    } 

}

addWaitlist();