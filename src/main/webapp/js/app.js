const $ = id => document.getElementById(id);
const post = (url, body) => fetch(url, { method: 'POST', headers: { 'X-Requested-With': 'fetch' }, body });

if ($('login')) {
  $('show').onchange = e => $('login').password.type = e.target.checked ? 'text' : 'password';
  $('login').onsubmit = async e => {
    e.preventDefault();
    $('error').textContent = '';
    try {
      const res = await post('api/login', new URLSearchParams(new FormData(e.target)));
      const data = await res.json();
      if (res.ok) location.href = data.home;
      else $('error').textContent = data.error;
    } catch {
      $('error').textContent = 'Cannot reach the server. Check that Tomcat is running.';
    }
  };
}

if ($('nav')) {
  const pages = { 'Dashboard': 'dashboard.html', 'Patient Registration': 'registration.html',
    'Patient Queue': 'queue.html', 'Doctor Dashboard': 'doctor.html', 'Reports': 'reports.html' };
  fetch('api/me').then(r => r.ok ? r.json() : Promise.reject()).then(me => {
    $('who').textContent = me.name;
    for (const m of me.modules) {
      const a = Object.assign(document.createElement('a'), { textContent: m, href: pages[m] });
      if (location.pathname.endsWith(pages[m])) a.className = 'active';
      $('nav').append(a);
    }
  }).catch(() => location.href = 'login.html');
  $('logout').onclick = async () => { await post('api/logout'); location.href = 'login.html'; };
}
