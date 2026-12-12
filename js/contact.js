/* Nova Store — contact form validation. */
(() => {
  "use strict";
  const form = document.getElementById("contact-form");
  if (!form) return;
  const success = document.getElementById("contact-success");
  const submit = form.querySelector('button[type="submit"]');
  const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;

  const rules = {
    name: (v) => (!v ? "Please enter your name." : v.length < 2 ? "Your name needs at least 2 characters." : ""),
    email: (v) => (!v ? "Please enter your email address." : !EMAIL.test(v) ? "Enter a valid email, like name@example.com." : ""),
    message: (v) => (!v ? "Please write a message." : v.length < 10 ? "Your message needs at least 10 characters." : "")
  };

  function check(field) {
    const input = form.elements[field];
    const msg = rules[field](input.value.trim());
    const wrap = input.closest(".form-field");
    wrap.classList.toggle("invalid", Boolean(msg));
    wrap.querySelector(".field-error").textContent = msg;
    input.setAttribute("aria-invalid", Boolean(msg));
    return !msg;
  }

  Object.keys(rules).forEach((f) => {
    const input = form.elements[f];
    input.addEventListener("blur", () => check(f));
    input.addEventListener("input", () => { if (input.closest(".form-field").classList.contains("invalid")) check(f); });
  });

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const results = Object.keys(rules).map(check);
    if (results.includes(false)) {
      const bad = Object.keys(rules).find((f) => form.elements[f].getAttribute("aria-invalid") === "true");
      form.elements[bad].focus();
      return;
    }
    const payload = Object.fromEntries(Object.keys(rules).map((f) => [f, form.elements[f].value.trim()]));
    submit.disabled = true; submit.classList.add("is-loading"); submit.textContent = "Sending";
    try {
      const res = await NovaAPI.contact.send(payload);
      success.querySelector("[data-name]").textContent = payload.name.split(" ")[0];
      success.querySelector("small").hidden = !res.simulated;
      form.hidden = true;
      success.hidden = false;
      success.focus();
    } catch (err) {
      Nova.toast("We couldn't send your message. Please try again.");
    } finally {
      submit.disabled = false; submit.classList.remove("is-loading"); submit.textContent = "Send message";
    }
  });

  document.getElementById("contact-again").addEventListener("click", () => {
    form.reset();
    form.querySelectorAll(".form-field").forEach((w) => { w.classList.remove("invalid"); w.querySelector(".field-error").textContent = ""; });
    success.hidden = true; form.hidden = false;
    form.elements.name.focus();
  });
})();
