const BASE_URL = "http://localhost:8080/api";

function go(page){ location.href = page }

function saveUser(u){ localStorage.setItem("user", JSON.stringify(u)) }
function getUser(){ return JSON.parse(localStorage.getItem("user")) }

function register() {

  const nameInput = document.getElementById("name");
  const emailInput = document.getElementById("email");
  const passwordInput = document.getElementById("password");

  fetch(`${BASE_URL}/users/register`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      name: nameInput.value,
      email: emailInput.value,
      password: passwordInput.value
    })
  })
  .then(async res => {
    const data = await res.json();
    if (!res.ok) {
      alert(data.error || "Registration failed");
      return;
    }
    alert("Registration successful. Please login.");
    go("login.html");
  });
}

function login() {
  fetch(`${BASE_URL}/users/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      email: email.value,
      password: password.value
    })
  })
  .then(async res => {
    const data = await res.json();

    if (!res.ok) {
      // 🔥 SHOW BACKEND ERROR MESSAGE
      alert(data.error || "Invalid email or password");
      return;
    }

    saveUser(data);
    go("dashboard.html");
  })
  .catch(() => alert("Server error. Try again."));
}

function loadDashboard(){
  const u = getUser();
  username.innerText = u.name;
  loadBalance();
}

function loadBalance(){
  const u = getUser();
  fetch(`${BASE_URL}/transactions/balance/${u.accountNumber}`)
  .then(r=>r.json())
  .then(d=>{
    balance.innerText = "₹"+d.balance;
  });
}

function show(type){
  const u = getUser();

  if(type==="deposit"){
    content.innerHTML = `
      <input id="amt" placeholder="Amount">
      <button onclick="deposit()">Deposit</button>`;
  }

  if(type==="transfer"){
    content.innerHTML = `
      <input id="to" placeholder="To Account">
      <input id="amt" placeholder="Amount">
      <button onclick="transfer()">Send</button>`;
  }

  if(type==="history"){
    fetch(`${BASE_URL}/transactions/history/${u.accountNumber}`)
    .then(r=>r.json())
    .then(list=>{
      content.innerHTML = list.map(t=>
        `<p>${t.fromAccount} → ${t.toAccount} ₹${t.amount}</p>`
      ).join("");
    });
  }

  if(type==="account"){
    content.innerHTML = `
      <p>Name: ${u.name}</p>
      <p>Email: ${u.email}</p>
      <p>Account: ${u.accountNumber}</p>
      <p>Status: ${u.status}</p>`;
  }
}

function deposit(){
  const u=getUser();
  fetch(`${BASE_URL}/transactions/deposit`,{
    method:"POST",
    headers:{"Content-Type":"application/json"},
    body:JSON.stringify({
      accountNumber:u.accountNumber,
      amount:amt.value
    })
  }).then(()=>loadBalance());
}

function transfer(){
  const u=getUser();
  fetch(`${BASE_URL}/transactions/transfer`,{
    method:"POST",
    headers:{"Content-Type":"application/json"},
    body:JSON.stringify({
      fromAccount:u.accountNumber,
      toAccount:to.value,
      amount:amt.value
    })
  }).then(()=>loadBalance());
}

function logout(){
  localStorage.clear();
  go("index.html");
}
