(function () {
  function getAccessToken() {
    return sessionStorage.getItem("mall_access_token");
  }

  function apiUrl(path) {
    if (!path.startsWith("/")) path = "/" + path;
    const m = document.querySelector('meta[name="mall-api-base"]');
    const base = m && m.content && m.content.trim();
    if (!base) return path;
    return base.replace(/\/$/, "") + path;
  }

  function authHeaders() {
    const t = getAccessToken();
    const h = {};
    if (t) h.Authorization = "Bearer " + t;
    return h;
  }

  async function fetchJsonBody(res) {
    const text = await res.text();
    if (!text) return { parseOk: true, body: null };
    try {
      return { parseOk: true, body: JSON.parse(text) };
    } catch (e) {
      console.error("mall API 响应非 JSON", res.status, (text || "").slice(0, 500), e);
      return { parseOk: false, body: null, raw: text };
    }
  }

  function redirectToLogin() {
    window.location.href = "login.html?next=" + encodeURIComponent("user-address-add.html");
  }

  function bindLogout() {
    const btn = document.getElementById("uaa-btn-logout");
    if (!btn) return;
    btn.hidden = false;
    btn.addEventListener("click", function () {
      sessionStorage.removeItem("mall_access_token");
      sessionStorage.removeItem("mall_username");
      window.location.href = "index.html";
    });
  }

  function showMsg(text, isErr) {
    const el = document.getElementById("uaa-msg");
    if (!el) return;
    el.hidden = !text;
    el.textContent = text || "";
    el.className = "uc-orders-status" + (isErr ? " err" : text ? " ok" : "");
  }

  if (!getAccessToken()) {
    redirectToLogin();
    return;
  }

  const brief = document.getElementById("uaa-header-brief");
  const un = sessionStorage.getItem("mall_username") || "";
  if (brief) brief.textContent = un ? "你好，" + un : "";

  bindLogout();

  const form = document.getElementById("uaa-form");
  if (!form) return;

  form.addEventListener("submit", async function (e) {
    e.preventDefault();
    showMsg("正在保存…", false);
    const fd = new FormData(form);
    const payload = {
      receiverName: (fd.get("receiverName") || "").toString().trim(),
      phone: (fd.get("phone") || "").toString().trim(),
      province: (fd.get("province") || "").toString().trim(),
      city: (fd.get("city") || "").toString().trim(),
      district: (fd.get("district") || "").toString().trim(),
      detailLine: (fd.get("detailLine") || "").toString().trim(),
      defaultAddress: fd.get("defaultAddress") === "on",
    };
    try {
      const res = await fetch(apiUrl("/api/address"), {
        method: "POST",
        headers: Object.assign({ "Content-Type": "application/json" }, authHeaders()),
        body: JSON.stringify(payload),
      });
      if (res.status === 401) {
        redirectToLogin();
        return;
      }
      const parsed = await fetchJsonBody(res);
      if (!parsed.parseOk) {
        showMsg("HTTP " + res.status + "，响应非 JSON", true);
        window.alert("HTTP " + res.status + "，响应非 JSON，请打开控制台查看详情");
        return;
      }
      const body = parsed.body;
      if (!body || body.code !== 0) {
        const m = (body && (body.message || body.msg)) || "保存失败（HTTP " + res.status + "）";
        showMsg(m, true);
        window.alert(m);
        return;
      }
      showMsg("保存成功，正在返回…", false);
      window.location.href = "user-center.html#address";
    } catch (err) {
      console.warn(err);
      showMsg("请求失败", true);
      window.alert("请求失败");
    }
  });
})();
