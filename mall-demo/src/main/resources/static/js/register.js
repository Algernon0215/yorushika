(function () {
  function isOk(body) {
    return body && body.code === 0;
  }

  function getAuthBase() {
    const m = document.querySelector('meta[name="mall-auth-base"]');
    const v = m && m.content && m.content.trim();
    return v || "http://localhost:8082";
  }

  const registerMsg = document.getElementById("register-msg");
  const registerSubmit = document.getElementById("register-submit");

  registerSubmit.addEventListener("click", async () => {
    registerMsg.textContent = "";
    registerMsg.classList.remove("ok");
    const username = (document.getElementById("reg-username").value || "").trim();
    const password = document.getElementById("reg-password").value || "";
    const nicknameRaw = (document.getElementById("reg-nickname").value || "").trim();
    if (!username || !password) {
      registerMsg.textContent = "请输入用户名和密码";
      return;
    }
    if (username.length < 3) {
      registerMsg.textContent = "用户名至少 3 个字符";
      return;
    }
    if (password.length < 6) {
      registerMsg.textContent = "密码至少 6 个字符";
      return;
    }
    const payload = { username, password };
    if (nicknameRaw) {
      payload.nickname = nicknameRaw;
    }
    registerMsg.textContent = "提交中…";
    try {
      const res = await fetch(getAuthBase() + "/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      const body = await res.json();
      if (!isOk(body)) {
        registerMsg.textContent = body.message || "注册失败";
        return;
      }
      window.location.replace(
        "login.html?from=register&u=" + encodeURIComponent(username)
      );
    } catch (e) {
      console.warn(e);
      registerMsg.textContent =
        "无法连接认证服务，请确认 mall-auth 已启动，或检查 mall-auth-base";
    }
  });
})();
