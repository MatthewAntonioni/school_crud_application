function getLoan(){

    const params = new URLSearchParams(window.location.search);
    
    const bookID = params.get("id");

    const title = params.get("Title");

    const user = JSON.parse(localStorage.getItem("user"));

    const memberID = user.id;

    document.getElementById("bookTitle").textContent = title;

    document.getElementById("confirm").onclick = async () =>{

        try{

            console.log(`bookID: ${bookID}, memberID: ${memberID}`);

            const response = await fetch(`https://api.dfg-h.com/api/l_table/create?bookID=${bookID}&memberID=${memberID}`,{

                method: "POST"

            }

            );

            if(response.ok){

                alert("Loan created successfully!");
                window.location.href = "../library_search/index.html";

        }else{

              alert("Your loan has been rejected.");
              window.location.href = "../library_search/index.html";

        }

    }catch(error){

        alert("cannot connect to server");
        window.location.href = "../library_search/index.html";

    }

};


document.getElementById("cancel").onclick = async () =>{

window.location.href = "../library_search/index.html";

};



}

getLoan();