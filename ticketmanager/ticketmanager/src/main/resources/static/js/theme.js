(() => {
  const KEY = 'tm-theme';
  const root = document.documentElement;

  function apply(theme) {
    const isDark = theme === 'dark';
    root.classList.toggle('dark', isDark);
    root.style.colorScheme = isDark ? 'dark' : 'light';
    
    // Toggle icons with more explicit control
    document.querySelectorAll('[data-theme-icon="sun"]').forEach(n => {
      if (isDark) {
        n.classList.remove('d-none');
        n.style.display = 'inline-block';
      } else {
        n.classList.add('d-none');
        n.style.display = 'none';
      }
    });
    
    document.querySelectorAll('[data-theme-icon="moon"]').forEach(n => {
      if (isDark) {
        n.classList.add('d-none');
        n.style.display = 'none';
      } else {
        n.classList.remove('d-none');
        n.style.display = 'inline-block';
      }
    });
  }

  const saved = localStorage.getItem(KEY);
  const start = saved || (matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
  apply(start);

  // Enhanced click handler with debugging
  document.addEventListener('click', e => {
    const btn = e.target.closest('[data-theme-toggle]');
    if (!btn) return;
    
    // Prevent event bubbling
    e.preventDefault();
    e.stopPropagation();
    
    console.log('Theme toggle clicked'); // Debug log
    
    const next = root.classList.contains('dark') ? 'light' : 'dark';
    localStorage.setItem(KEY, next);
    apply(next);
    
    console.log('Theme changed to:', next); // Debug log
    console.log('Moon icon visible:', !document.querySelector('[data-theme-icon="moon"]').classList.contains('d-none'));
    console.log('Sun icon visible:', !document.querySelector('[data-theme-icon="sun"]').classList.contains('d-none'));
  });

  // Additional event listeners for better compatibility
  document.addEventListener('DOMContentLoaded', () => {
    // Reapply theme on page loadd
    const saved = localStorage.getItem(KEY);
    if (saved) {
      apply(saved);
    }
    
    // Add click handlers to all theme toggle buttons
    document.querySelectorAll('[data-theme-toggle]').forEach(btn => {
      btn.addEventListener('click', (e) => {
        e.preventDefault();
        e.stopPropagation();
        
        const next = root.classList.contains('dark') ? 'light' : 'dark';
        localStorage.setItem(KEY, next);
        apply(next);
      });
    });
  });

  // fallback pt. onclick inline, dacă vrei: <button onclick="__toggleTheme()">
  window.__toggleTheme = () => {
    const next = root.classList.contains('dark') ? 'light' : 'dark';
    localStorage.setItem(KEY, next);
    apply(next);
  };
})();
