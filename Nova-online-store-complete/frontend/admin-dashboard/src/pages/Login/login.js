document.getElementById("app").innerHTML = `<div class="login"><form class="card modal" id="f">
  <div class="logo">nova<span>store.</span><em>Admin</em></div>
  <label>Email<input class="field" name="email" type="email" required></label>
  <label>Password<input class="field" name="password" type="password" required></label>
  <p class="bad-text" id="err"></p><button class="btn big">Sign in</button>
  <p class="sub">Prototype workspace: with no API_URL set, any details open the demo session.</p></form></div>`;
document.getElementById("f").onsubmit = async (e) => {
  e.preventDefault();
  try { await Auth.login(Object.fromEntries(new FormData(e.target))); location.href = "index.html"; }
  catch (x) { document.getElementById("err").textContent = x.message; }
};
