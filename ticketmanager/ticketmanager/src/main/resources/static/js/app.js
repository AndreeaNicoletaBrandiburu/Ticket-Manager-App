// tiny helper for toasts
window.toast = (msg, ms=2000) => {
  let el = document.querySelector('.toast');
  if(!el){ el = document.createElement('div'); el.className='toast'; document.body.appendChild(el); }
  el.textContent = msg; el.classList.add('show');
  setTimeout(()=> el.classList.remove('show'), ms);
};

// keep last list filters in URL after actions (so pagination/actions preserve view)
(function(){
  const keep = document.querySelector('[data-keep-query]');
  if(!keep) return;
  document.querySelectorAll('[data-keep-query] a, [data-keep-query] button[data-href]')
    .forEach(el=>{
      const href = el.getAttribute('href') || el.dataset.href;
      if(!href) return;
      const q = location.search;
      if(q && !href.includes('?')) el.setAttribute(el.tagName==='BUTTON'?'data-href':'href', href+q);
    });
})();

// confirm on destructive buttons if they carry data-confirm
document.addEventListener('click', (e)=>{
  const t = e.target.closest('[data-confirm]');
  if(!t) return;
  if(!confirm(t.dataset.confirm)) e.preventDefault();
});
