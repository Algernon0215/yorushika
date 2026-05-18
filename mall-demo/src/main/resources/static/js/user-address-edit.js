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
    const id = new URLSearchParams(window.location.search).get("id") || "";
    const next =
      "user-address-edit.html" + (id ? "?id=" + encodeURIComponent(id) : "");
    window.location.href = "login.html?next=" + encodeURIComponent(next);
  }

  function bindLogout() {
    const btn = document.getElementById("uae-btn-logout");
    if (!btn) return;
    btn.hidden = false;
    btn.addEventListener("click", function () {
      sessionStorage.removeItem("mall_access_token");
      sessionStorage.removeItem("mall_username");
      window.location.href = "index.html";
    });
  }

  function showMsg(text, isErr) {
    const el = document.getElementById("uae-msg");
    if (!el) return;
    el.hidden = !text;
    el.textContent = text || "";
    el.className = "uc-orders-status" + (isErr ? " err" : text ? " ok" : "");
  }

  function ucStr(v) {
    return v == null ? "" : String(v);
  }

  if (!getAccessToken()) {
    redirectToLogin();
    return;
  }

  const params = new URLSearchParams(window.location.search);
  const addrId = (params.get("id") || "").trim();
  if (!addrId || !/^\d+$/.test(addrId)) {
    showMsg("缺少或非法的地址 id", true);
    return;
  }

  const brief = document.getElementById("uae-header-brief");
  const un = sessionStorage.getItem("mall_username") || "";
  if (brief) brief.textContent = un ? "你好，" + un : "";

  bindLogout();

  const form = document.getElementById("uae-form");
  if (!form) return;

  (async function loadOne() {
    showMsg("正在加载…", false);
    try {
      const res = await fetch(apiUrl("/api/address"), { headers: authHeaders() });
      if (res.status === 401) {
        redirectToLogin();
        return;
      }
      const parsed = await fetchJsonBody(res);
      if (!parsed.parseOk || !parsed.body || parsed.body.code !== 0) {
        showMsg("加载地址列表失败", true);
        return;
      }
      const rows = Array.isArray(parsed.body.data) ? parsed.body.data : [];
      const row = rows.find(function (a) {
        return String(a.id != null ? a.id : "") === addrId;
      });
      if (!row) {
        showMsg("未找到该地址，可能已被删除", true);
        return;
      }
      form.querySelector('[name="receiverName"]').value = ucStr(row.receiverName || row.receiver_name);
      form.querySelector('[name="phone"]').value = ucStr(row.phone);
      form.querySelector('[name="province"]').value = ucStr(row.province);
      form.querySelector('[name="city"]').value = ucStr(row.city);
      form.querySelector('[name="district"]').value = ucStr(row.district);
      form.querySelector('[name="detailLine"]').value = ucStr(row.detailLine || row.detail_line);
      form.querySelector('[name="defaultAddress"]').checked = !!(row.defaultAddress != null
        ? row.defaultAddress
        : row.default_address);
      form.hidden = false;
      showMsg("", false);
    } catch (e) {
      console.warn(e);
      showMsg("加载失败", true);
    }
  })();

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
      const res = await fetch(apiUrl("/api/address/" + addrId), {
        method: "PUT",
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
