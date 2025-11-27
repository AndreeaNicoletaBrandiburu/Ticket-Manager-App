window.tmToast = function (message, type="success") {
  const id = "tm_toast_"+Date.now();
  const container = document.querySelector(".toast-container") || (()=>{
    const c = document.createElement("div");
    c.className = "toast-container"; document.body.appendChild(c); return c;
  })();
  const toast = document.createElement("div");
  toast.className = "toast align-items-center text-white border-0 show";
  toast.role = "alert"; toast.id = id;
  toast.style.background = type==="success" ? "#16a34a" : (type==="error" ? "#ef4444" : "#2563eb");
  toast.innerHTML =
    `<div class="d-flex">
      <div class="toast-body">${message}</div>
      <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
     </div>`;
  container.appendChild(toast);
  setTimeout(()=>toast.remove(), 3500);
};
