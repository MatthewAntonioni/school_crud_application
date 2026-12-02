function getLoan(){

    const params = new URLSearchParams(window.location.search);
    
    const id = URLSearchParams.get("id");

    const title = URLSearchParams.get("Title");

    const user = JSON.parse(localStorage.getItem("user"));

    const memberID = user.id;

    document.getElementById("bookTitle").textContent = title;

    document.getElementById("confirm").onclick = async () =>{

        try{

            const response = await fetch(`https://api.dfg-h.com/api/ltable/create?bookID=${bookID}&memberID=${memberID}`,{

                method: "POST"

            }

            );

            if(response.ok){

                alert("Loan created successfully!");

        }else{

              alert("Your loan has been rejected.");

        }

    }catch(error){

        alert("cannot connect to server");

    }

};



}

getloan();