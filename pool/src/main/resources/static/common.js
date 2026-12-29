const PAGES = [
  ["index.html", "Dashboard"], ["members.html", "Members"],
  ["memberships.html", "Memberships"], ["tap.html", "Check-in"],
  ["reports.html", "Reports"]
];
const COLORS = ["#0d6efd", "#fd7e14", "#20c997", "#6f42c1", "#d63384"];
const MONTHS = ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"];
const $ = id => document.getElementById(id);

const current = location.pathname.split("/").pop() || "index.html";
document.body.insertAdjacentHTML("afterbegin", `
  <nav class="navbar navbar-expand-md navbar-dark mb-4">
    <div class="container">
      <a class="navbar-brand" href="index.html">Pool Manager</a>
      <button class="navbar-toggler" data-bs-toggle="collapse" data-bs-target="#menu">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" id="menu">
        <div class="navbar-nav">
          ${PAGES.map(([url, name]) =>
            `<a class="nav-link ${url === current ? "active" : ""}" href="${url}">${name}</a>`).join("")}
        </div>
      </div>
    </div>
  </nav>
  <div class="container"><div id="alert"></div></div>`);

let alertTimer;
function showAlert(message, type = "success") {
  $("alert").innerHTML = `<div class="alert alert-${type}">${esc(message)}</div>`;
  clearTimeout(alertTimer);
  alertTimer = setTimeout(() => $("alert").innerHTML = "", 4000);
}

function esc(value) {
  const div = document.createElement("div");
  div.textContent = value ?? "";
  return div.innerHTML;
}

function xsrf() {
  return decodeURIComponent((document.cookie.match(/XSRF-TOKEN=([^;]+)/) || [])[1] || "");
}

async function api(path, method = "GET", body) {
  try {
    const headers = { "X-XSRF-TOKEN": xsrf() };
    if (body) headers["Content-Type"] = "application/json";
    const res = await fetch("/api" + path, {
      method, headers, body: body ? JSON.stringify(body) : undefined
    });
    if (res.status === 401) location.href = "login.html";
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || "Request failed");
    return data;
  } catch (e) {
    showAlert(e.message, "danger");
    throw e;
  }
}

const money = n => Number(n).toLocaleString() + " MMK";

function thisMonth() {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
}

function rows(id, list, toRow, columns, emptyText) {
  $(id).innerHTML = list.map(toRow).join("") ||
    `<tr><td colspan="${columns}" class="text-muted">${emptyText}</td></tr>`;
}

const charts = {};
function drawChart(id, type, labels, data, color) {
  charts[id]?.destroy();
  charts[id] = new Chart($(id), {
    type,
    data: { labels, datasets: [{ label: "", data, backgroundColor: color, borderColor: color }] },
    options: {
      maintainAspectRatio: false,
      animation: false,
      plugins: { legend: { display: type === "pie", position: "bottom" } },
      scales: type === "pie" ? {} : { y: { beginAtZero: true, ticks: { precision: 0 } } }
    }
  });
}

function tapCard(r) {
  const left = r.visitsRemaining ?? 0;
  const showSquares = r.allowed || r.message === "No visits left";
  const squares = Array.from({ length: 30 }, (_, i) =>
    `<span class="sq ${i < left ? "free" : ""}"></span>`).join("");

  return `
    <div class="alert alert-${r.allowed ? "success" : "danger"} text-center mb-0">
      <h2>${esc(r.message)}</h2>
      <h5>${esc(r.memberName)}</h5>
      ${showSquares ? `<div class="squares">${squares}</div><div>${left} of 30 visits left</div>` : ""}
      ${r.allowed ? `<div>Expires: ${r.expiryDate}</div>` : ""}
    </div>`;
}

document.body.insertAdjacentHTML("beforeend", `<div id="tapPopup"></div>`);
let popupTimer;

function showTap(r) {
  $("tapPopup").innerHTML = `<div class="popup-box">${tapCard(r)}</div>`;
  $("tapPopup").style.display = "flex";
  clearTimeout(popupTimer);
  popupTimer = setTimeout(hideTap, 6000);
}

function hideTap() {
  $("tapPopup").style.display = "none";
}

$("tapPopup").onclick = hideTap;

new EventSource("/api/taps/stream")
  .addEventListener("tap", e => showTap(JSON.parse(e.data)));

 document.querySelector("#menu").insertAdjacentHTML("beforeend",
   `<button id="logout" class="btn btn-sm btn-outline-light ms-md-auto">Log out</button>`);

 $("logout").onclick = async () => {
   await fetch("/logout", { method: "POST", headers: { "X-XSRF-TOKEN": xsrf() } });
   location.href = "login.html";
 };

 api("/me").then(me => {
   if (me.mustChangePassword) location.href = "change-password.html";
   else if (me.role === "SUPER_ADMIN") {
     $("logout").insertAdjacentHTML("beforebegin",
       `<a class="nav-link" href="admin.html">Admins</a>`);
   }
 });