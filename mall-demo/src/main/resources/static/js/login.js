(function () {
  /** 与 mall-common 一致：成功 code 为 0 */
  function isOk(body) {
    return body && body.code === 0;
  }

  function getAuthBase() {
    const m = document.querySelector('meta[name="mall-auth-base"]');
    const v = m && m.content && m.content.trim();
    return v || "http://localhost:8082";
  }

  const msg = document.getElementById("login-msg");
  const btn = document.getElementById("login-submit");
  const pwd = document.getElementById("login-password");
  const usernameInput = document.getElementById("login-username");

  const params = new URLSearchParams(window.location.search);
  const u = params.get("u");
  if (u && usernameInput) {
    usernameInput.value = u;
  }
  if (params.get("from") === "register" && msg) {
    msg.classList.add("ok");
    msg.textContent = "注册成功，请输入密码登录。";
  }

  pwd.addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
      btn.click();
    }
  });

  btn.addEventListener("click", async () => {
    const username = (usernameInput.value || "").trim();
    const password = pwd.value || "";
    if (!username || !password) {
      msg.classList.remove("ok");
      msg.textContent = "请输入用户名和密码";
      return;
    }
    msg.classList.remove("ok");
    msg.textContent = "登录中…";
    try {
      const res = await fetch(getAuthBase() + "/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ username, password }),
      });
      const body = await res.json();
      if (!isOk(body) || !body.data || !body.data.accessToken) {
        msg.textContent = body.message || "登录失败";
        return;
      }
      sessionStorage.setItem("mall_access_token", body.data.accessToken);
      sessionStorage.setItem("mall_username", body.data.username || username);
      const next = params.get("next");
      const indexPath =
        document.querySelector('meta[name="mall-index-path"]')?.content?.trim() || "index.html";
      const safeNext =
          next && typeof next === "string" && /^[a-zA-Z0-9._-]+\.html(\?[a-zA-Z0-9._&=%-]*)?$/.test(next)
            ? next
            : null;
      window.location.replace(safeNext || indexPath);
    } catch (e) {
      console.warn(e);
      msg.textContent =
        "无法连接认证服务，请确认 mall-auth 已启动，或在页面 meta mall-auth-base 中修改地址";
    }
  });
})();
