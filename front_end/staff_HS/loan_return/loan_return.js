async function loan_return(){

const response = await fetch("https://api.dfg-h.com/api/l_table/show");

const data = await response.json();

const table = document.getElementById("lrt");

for(let i = 0; i < data.length; i++){

    const row = table.insertRow();

    row.insertCell().textContent = data[i][0]
    row.insertCell().textContent= data[i][1]
     row.insertCell().textContent= data[i][2]

    const loanID = data[i][0];

    const button = document.createElement("button");

    button.textContent = "returned";

    button.onclick = async () =>{

        const response = await fetch(`https://api.dfg-h.com/api/l_table/return?loanID=${loanID}`,{

            method: "POST"

        });

        if(response.ok){

            alert("book returned");

        }else{

            alert("book failed to be returned")

        }

    }

     row.insertCell().appendChild(button);

}

}

loan_return();

async function searchLoan(){

    const search = document.getElementById("searchInput").value;

    const response = await fetch(`https://api.dfg-h.com/api/l_table/search?search=${encodeURIComponent(search)}`);

    const entry = await response.json();

    const table = document.getElementById("lrt");

    table.innerHTML=""; //this will clear out any pervious search result so results dont stack up on each other

    for(let i = 0; i <entry.length; i++){

        const row = table.insertRow();

        row.insertCell().textContent = entry[i][0];
         row.insertCell().textContent = entry[i][1];
          row.insertCell().textContent = entry[i][2];
          
        const loanID = [i][0];

    const button = document.createElement("button");

    button.textContent = "returned";

    button.onclick = async () =>{

        const response = await fetch(`https://api.dfg-h.com/api/l_table/return?loanID=${loanID}`,{

            method: "POST"

        });

        if(response.ok){

            alert("book returned");

        }else{

            alert("book failed to be returned")

        }

    }

     row.insertCell().appendChild(button);

           

    }


}

document.getElementById("searchbutton").onclick = searchLoan;