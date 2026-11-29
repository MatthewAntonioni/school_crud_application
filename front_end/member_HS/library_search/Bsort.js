async function loadEntries(){

    const responce = await fetch('https://api.dfg-h.com/api/b_Table');

    const data = await responce.json();

    const table = document.getElementById("B_table");

   for(let i = 0; i <data.length; i++){

    const row = table.insertRow();

    row.insertCell().textContent = data[i][0];
    row.insertCell().textContent = data[i][1];
    row.insertCell().textContent = data[i][2];
    row.insertCell().textContent = data[i][3];

    const button = document.createElement("button");

    button.textContent = "loan"

    button.onclick = async () => {

        const count = await count_l(data[i][0])

        //count(B_ID) <= b.Copies then loan

        if(count < data[i][3]){

            window.location.href = `../loan/index.html?id=${data[i][0]}&Title=${encodeURIComponent(data[i][1])}`;

        }else{

            window.location.href = `../waitlist/index.html?id=${data[i][0]}&Title=${encodeURIComponent(data[i][1])}`;

        }

    }

    row.insertCell().appendChild(button);

   }


}

loadEntries();

async function count_l(id){

    const responce = await fetch(`https://api.dfg-h.com/api/l_table/${id}`);

    if(!responce.ok){

        throw new Error("Failed to retireeve loan count")

    }

    return await responce.json();

}