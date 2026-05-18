(function () {
  const PANEL_IDS = {
    orders: "uc-panel-orders",
    account: "uc-panel-account",
    address: "uc-panel-address",
    favorites: "uc-panel-favorites",
  };

  function getAccessToken() {
    return sessionStorage.getItem("mall_access_token");
  }

  function getAuthBase() {
    const m = document.querySelector('meta[name="mall-auth-base"]');
    const v = m && m.content && m.content.trim();
    return v || "http://localhost:8082";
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

  /** 避免 res.json() 在网关返回 HTML/503 页时抛错，便于在界面看到 HTTP 状态与片段。 */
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
    const next = encodeURIComponent("user-center.html");
    window.location.href = "login.html?next=" + next;
  }

  function showPanel(name) {
    const id = PANEL_IDS[name] || PANEL_IDS.orders;
    Object.keys(PANEL_IDS).forEach(function (key) {
      const el = document.getElementById(PANEL_IDS[key]);
      if (!el) return;
      el.hidden = PANEL_IDS[key] !== id;
      el.classList.toggle("is-active", PANEL_IDS[key] === id);
    });
    document.querySelectorAll("#uc-nav .uc-nav-item").forEach(function (a) {
      a.classList.toggle("is-active", (a.getAttribute("data-panel") || "") === name);
    });
    if (name === "orders") {
      loadOrders();
    } else if (name === "address") {
      loadAddresses();
    }
  }

  function escapeHtml(s) {
    const d = document.createElement("div");
    d.textContent = s == null ? "" : String(s);
    return d.innerHTML;
  }

  var orderState = {
    page: 1,
    size: 5,
    tab: "all",
  };

  function formatDateTimeJd(v) {
    if (v == null || v === "") return "—";
    try {
      var d = new Date(v);
      if (isNaN(d.getTime())) return String(v);
      var y = d.getFullYear();
      var m = String(d.getMonth() + 1).padStart(2, "0");
      var day = String(d.getDate()).padStart(2, "0");
      var h = String(d.getHours()).padStart(2, "0");
      var mi = String(d.getMinutes()).padStart(2, "0");
      var s = String(d.getSeconds()).padStart(2, "0");
      return y + "-" + m + "-" + day + " " + h + ":" + mi + ":" + s;
    } catch (e) {
      return String(v);
    }
  }

  function recipientFromShip(summary) {
    var s = summary == null ? "" : String(summary).trim();
    if (!s) return "—";
    var idx = s.indexOf("·");
    if (idx > 0) return s.slice(0, idx).trim() || "—";
    return s.length > 24 ? s.slice(0, 24) + "…" : s;
  }

  function statusLabelZh(st) {
    if (st === "PAID") return "已完成";
    if (st === "PENDING") return "待付款";
    if (st === "EXPIRED") return "已关闭";
    return st || "—";
  }

  function setActiveOrderTab(tab) {
    var nav = document.getElementById("jd-order-tabs");
    if (!nav) return;
    nav.querySelectorAll("[data-order-tab]").forEach(function (btn) {
      btn.classList.toggle("is-active", (btn.getAttribute("data-order-tab") || "") === tab);
    });
  }

  function renderOrderCard(o) {
    var id = o.id != null ? o.id : "";
    var out = (o.outTradeNo != null ? o.outTradeNo : o.out_trade_no) || "";
    var amt = o.amount != null ? o.amount : 0;
    var cur = o.currency != null ? o.currency : "CNY";
    var st = o.status != null ? o.status : "";
    var ship = o.shipToSummary != null ? o.shipToSummary : o.ship_to_summary != null ? o.ship_to_summary : "";
    var recv = recipientFromShip(ship);
    var created = formatDateTimeJd(o.createdAt || o.created_at);
    var stZh = statusLabelZh(st);
    var actHtml =
      st === "PAID"
        ? '<button type="button" class="jd-order-act-btn" disabled>查看发票</button>'
        : st === "PENDING"
          ? '<button type="button" class="jd-order-act-btn jd-order-mock-pay" data-order-pay="' +
            escapeHtml(String(id)) +
            '">立即支付</button>'
          : st === "EXPIRED"
            ? '<a href="cart.html" class="jd-order-act-btn" style="text-decoration:none;display:inline-block">重新购买</a>'
            : '<span class="jd-order-act-muted">—</span>';
    return (
      '<article class="jd-order-card">' +
      '<header class="jd-order-card-head">' +
      "<time>" +
      escapeHtml(created) +
      '</time><span class="jd-order-no">订单号：' +
      escapeHtml(String(id)) +
      '</span><a class="jd-order-head-detail" href="order-detail.html?id=' +
      encodeURIComponent(String(id)) +
      '">订单详情</a><span class="jd-order-shop">OnlineMall 官方旗舰店</span>' +
      '<button type="button" class="jd-order-del" data-order-del="' +
      escapeHtml(String(id)) +
      '" title="删除订单" aria-label="删除订单">🗑</button>' +
      "</header>" +
      '<div class="jd-order-card-body">' +
      '<div class="jd-order-goods">' +
      '<div class="jd-order-thumb jd-order-thumb--ph" aria-hidden="true">商品<br/>示意</div>' +
      '<div class="jd-order-goods-meta">' +
      '<p class="jd-order-goods-title">' +
      escapeHtml("在线商城支付单 · 商户单号 ") +
      escapeHtml(String(out).slice(0, 18)) +
      (String(out).length > 18 ? "…" : "") +
      '</p><div class="jd-order-goods-qty">x1</div></div></div>' +
      '<div class="jd-order-recv"><span>' +
      escapeHtml(recv) +
      "</span></div>" +
      '<div class="jd-order-amt"><strong>¥' +
      escapeHtml(formatPrice(amt)) +
      "</strong>" +
      '<div class="jd-order-payway">在线支付 / ' +
      escapeHtml(String(cur)) +
      "</div></div>" +
      '<div class="jd-order-st"><span class="jd-order-st-label">' +
      escapeHtml(stZh) +
      '</span><a href="order-detail.html?id=' +
      encodeURIComponent(String(id)) +
      '" class="jd-order-st-link">订单详情</a></div>' +
      '<div class="jd-order-act">' +
      actHtml +
      "</div></div></article>"
    );
  }

  function renderOrderPagination(total, totalPages, page, size) {
    var el = document.getElementById("jd-order-pagination");
    if (!el) return;
    if (total <= 0) {
      el.hidden = true;
      el.innerHTML = "";
      return;
    }
    el.hidden = false;
    var prevDis = page <= 1 ? " disabled" : "";
    var nextDis = totalPages > 0 && page >= totalPages ? " disabled" : "";
    el.innerHTML =
      '<span class="jd-order-page-total">共 ' +
      escapeHtml(String(total)) +
      " 条</span>" +
      '<button type="button" data-order-page="prev"' +
      prevDis +
      ">上一页</button>" +
      "<span>第 " +
      escapeHtml(String(page)) +
      " / " +
      escapeHtml(String(Math.max(totalPages, 1))) +
      " 页</span>" +
      '<button type="button" data-order-page="next"' +
      nextDis +
      ">下一页</button>" +
      '<label class="jd-order-page-size-wrap">每页 <select class="jd-order-page-size" aria-label="每页条数">' +
      [5, 10, 20]
        .map(function (n) {
          return (
            "<option" +
            (n === size ? " selected" : "") +
            ">" +
            n +
            "</option>"
          );
        })
        .join("") +
      "</select> 条</label>";
  }

  function bindOrderCenterOnce() {
    var panel = document.getElementById("uc-panel-orders");
    if (!panel || panel.dataset.orderCenterBound) return;
    panel.dataset.orderCenterBound = "1";
    panel.addEventListener("click", function (e) {
      var tabBtn = e.target.closest("[data-order-tab]");
      if (tabBtn) {
        var tab = tabBtn.getAttribute("data-order-tab") || "all";
        orderState.tab = tab;
        orderState.page = 1;
        setActiveOrderTab(tab);
        loadOrders();
        return;
      }
      if (e.target.closest("#jd-order-search-btn")) {
        orderState.page = 1;
        loadOrders();
        return;
      }
      if (e.target.closest(".jd-order-del")) {
        e.preventDefault();
        var delBtn = e.target.closest(".jd-order-del");
        var oid = delBtn && delBtn.getAttribute("data-order-del");
        if (!oid) return;
        if (!window.confirm("确定删除该订单？删除后不可恢复。")) return;
        deletePayOrder(oid);
        return;
      }
      if (e.target.closest(".jd-order-mock-pay")) {
        e.preventDefault();
        var mockPayBtn = e.target.closest(".jd-order-mock-pay");
        var payId = mockPayBtn && mockPayBtn.getAttribute("data-order-pay");
        if (!payId) return;
        var confirmPay = window.confirm(
          "是否确认支付？\n\n【确定】完成支付并跳转支付成功页。\n【取消】暂不支付；订单保持待付款，超时未支付将自动关闭（自提交订单时起算）。"
        );
        if (!confirmPay) {
          var stLine = document.getElementById("uc-orders-status");
          if (stLine) {
            stLine.textContent =
              "已取消本次支付。订单仍为待付款；超时未支付将自动关闭，您可稍后再次点击「立即支付」。";
            stLine.className = "jd-order-status-line";
          }
          return;
        }
        mockPayOrder(payId, mockPayBtn);
        return;
      }
      if (e.target.closest("[data-order-page]")) {
        var btn = e.target.closest("[data-order-page]");
        if (btn.disabled) return;
        var act = btn.getAttribute("data-order-page");
        if (act === "prev") orderState.page = Math.max(1, orderState.page - 1);
        else if (act === "next") orderState.page = orderState.page + 1;
        loadOrders();
      }
    });
    panel.addEventListener("change", function (e) {
      if (e.target.classList.contains("jd-order-page-size")) {
        orderState.size = parseInt(e.target.value, 10) || 5;
        orderState.page = 1;
        loadOrders();
      }
    });
    var monthsEl = document.getElementById("jd-order-months");
    if (monthsEl) {
      monthsEl.addEventListener("change", function () {
        orderState.page = 1;
        loadOrders();
      });
    }
    var searchInput = document.getElementById("jd-order-search");
    if (searchInput) {
      searchInput.addEventListener("keydown", function (e) {
        if (e.key === "Enter") {
          e.preventDefault();
          orderState.page = 1;
          loadOrders();
        }
      });
    }
    var recycle = document.getElementById("jd-order-recycle");
    if (recycle) {
      recycle.addEventListener("click", function (e) {
        e.preventDefault();
        window.alert("订单回收站为演示入口，未接后端。");
      });
    }
  }

  async function loadOrders() {
    var statusEl = document.getElementById("uc-orders-status");
    var listEl = document.getElementById("uc-orders-list");
    var pageEl = document.getElementById("jd-order-pagination");
    if (!listEl) return;

    if (orderState.tab === "review") {
      setActiveOrderTab("review");
      if (statusEl) {
        statusEl.textContent = "待评价为演示分类，与支付单数据未关联。";
        statusEl.className = "jd-order-status-line";
      }
      listEl.innerHTML =
        '<div class="uc-placeholder jd-order-empty"><p>暂无待评价订单（演示）。请切换「全部订单」或「已完成」查看支付记录。</p></div>';
      if (pageEl) {
        pageEl.hidden = true;
        pageEl.innerHTML = "";
      }
      return;
    }

    setActiveOrderTab(orderState.tab);

    var statusParam = "ALL";
    if (orderState.tab === "pending") statusParam = "PENDING";
    else if (orderState.tab === "paid") statusParam = "PAID";

    var monthsEl = document.getElementById("jd-order-months");
    var monthsVal = monthsEl ? parseInt(monthsEl.value, 10) : 3;
    if (isNaN(monthsVal)) monthsVal = 3;

    var searchEl = document.getElementById("jd-order-search");
    var q = searchEl && searchEl.value ? String(searchEl.value).trim() : "";

    var qs = new URLSearchParams();
    qs.set("page", String(orderState.page));
    qs.set("size", String(orderState.size));
    qs.set("status", statusParam);
    if (q) qs.set("q", q);
    if (monthsVal > 0) qs.set("months", String(monthsVal));

    if (statusEl) {
      statusEl.textContent = "正在加载订单…";
      statusEl.className = "jd-order-status-line";
    }

    try {
      var res = await fetch(apiUrl("/api/payment/orders/page?" + qs.toString()), { headers: authHeaders() });
      if (res.status === 401) {
        redirectToLogin();
        return;
      }
      var parsed = await fetchJsonBody(res);
      if (!parsed.parseOk) {
        if (statusEl) {
          statusEl.textContent = "HTTP " + res.status + "，响应非 JSON";
          statusEl.className = "jd-order-status-line err";
        }
        listEl.innerHTML = "";
        if (pageEl) {
          pageEl.hidden = true;
          pageEl.innerHTML = "";
        }
        return;
      }
      var body = parsed.body;
      if (!body || body.code !== 0) {
        if (statusEl) {
          statusEl.textContent = (body && body.message) || "加载订单失败";
          statusEl.className = "jd-order-status-line err";
        }
        listEl.innerHTML = "";
        if (pageEl) {
          pageEl.hidden = true;
          pageEl.innerHTML = "";
        }
        return;
      }
      var data = body.data;
      var rows = data && Array.isArray(data.content) ? data.content : [];
      var total = data && data.totalElements != null ? Number(data.totalElements) : 0;
      var totalPages = data && data.totalPages != null ? Number(data.totalPages) : 0;
      var page = data && data.page != null ? Number(data.page) : orderState.page;
      var size = data && data.size != null ? Number(data.size) : orderState.size;
      if (page > 1 && rows.length === 0 && total > 0) {
        orderState.page = 1;
        loadOrders();
        return;
      }
      if (statusEl) {
        var line = total ? "共 " + total + " 笔订单（当前第 " + page + " 页）" : "暂无订单";
        var checkoutTip = sessionStorage.getItem("mall_checkout_order_tip");
        if (checkoutTip) {
          sessionStorage.removeItem("mall_checkout_order_tip");
          line = checkoutTip + " " + line;
        }
        statusEl.textContent = line;
        statusEl.className = "jd-order-status-line" + (total ? " ok" : "");
      }
      if (!rows.length) {
        listEl.innerHTML =
          '<div class="uc-placeholder jd-order-empty"><p>暂无符合条件的支付单。请到 <a href="cart.html">购物车</a> 结算或调整筛选条件。</p></div>';
        renderOrderPagination(0, 0, page, size);
        return;
      }
      listEl.innerHTML = rows.map(renderOrderCard).join("");
      renderOrderPagination(total, totalPages, page, size);
    } catch (e) {
      console.warn(e);
      if (statusEl) {
        statusEl.textContent = "无法连接支付服务，请确认 mall-payment 与网关已启动";
        statusEl.className = "jd-order-status-line err";
      }
      listEl.innerHTML = "";
      if (pageEl) {
        pageEl.hidden = true;
        pageEl.innerHTML = "";
      }
    }
  }

  async function mockPayOrder(orderIdStr, btn) {
    var id = parseInt(orderIdStr, 10);
    if (!id || id < 1) return;
    if (btn) btn.disabled = true;
    try {
      var res = await fetch(apiUrl("/api/payment/orders/" + id + "/mock-pay"), {
        method: "POST",
        headers: Object.assign({ "Content-Type": "application/json" }, authHeaders()),
      });
      if (res.status === 401) {
        redirectToLogin();
        return;
      }
      var parsed = await fetchJsonBody(res);
      if (!parsed.parseOk) {
        window.alert("支付失败：响应非 JSON（HTTP " + res.status + "）");
        if (btn) btn.disabled = false;
        return;
      }
      var body = parsed.body;
      if (!body || body.code !== 0) {
        window.alert((body && body.message) || "支付失败");
        if (btn) btn.disabled = false;
        loadOrders();
        return;
      }
      var paid = body.data;
      var q = new URLSearchParams();
      if (paid && paid.id != null) q.set("orderId", String(paid.id));
      if (paid && paid.amount != null) q.set("amount", String(paid.amount));
      var outNo = paid && (paid.outTradeNo || paid.out_trade_no);
      if (outNo) q.set("out", String(outNo));
      window.location.href = "payment-success.html?" + q.toString();
    } catch (e) {
      console.warn(e);
      window.alert("支付失败：网络或服务异常");
      if (btn) btn.disabled = false;
    }
  }

  async function deletePayOrder(orderIdStr) {
    var id = parseInt(orderIdStr, 10);
    if (!id || id < 1) return;
    var statusEl = document.getElementById("uc-orders-status");
    try {
      var res = await fetch(apiUrl("/api/payment/orders/" + id), {
        method: "DELETE",
        headers: authHeaders(),
      });
      if (res.status === 401) {
        redirectToLogin();
        return;
      }
      var parsed = await fetchJsonBody(res);
      if (!parsed.parseOk) {
        window.alert("删除失败：响应非 JSON（HTTP " + res.status + "）");
        return;
      }
      var body = parsed.body;
      if (!body || body.code !== 0) {
        window.alert((body && body.message) || "删除失败");
        return;
      }
      if (statusEl) {
        statusEl.textContent = "已删除订单 #" + id;
        statusEl.className = "jd-order-status-line ok";
      }
      loadOrders();
    } catch (e) {
      console.warn(e);
      window.alert("删除失败：无法连接支付服务");
    }
  }

  function formatPrice(n) {
    var num = typeof n === "number" ? n : parseFloat(n);
    if (isNaN(num)) return "0.00";
    return num.toFixed(2);
  }

  const MAX_SHIP_ADDR = 25;

  function maskPhone(phone) {
    var raw = phone == null ? "" : String(phone).trim();
    if (!raw) return "—";
    var s = raw.replace(/\D/g, "");
    if (s.length < 7) return escapeHtml(raw);
    if (s.length === 11) return escapeHtml(s.slice(0, 3) + "****" + s.slice(7));
    return escapeHtml(s.slice(0, 3) + "****" + s.slice(-4));
  }

  function setShipAddrCounter(statusEl, n, mode, errText) {
    if (!statusEl) return;
    if (mode === "loading") {
      statusEl.textContent = "正在加载…";
      statusEl.className = "jd-ship-addr-counter";
      return;
    }
    if (mode === "err") {
      statusEl.textContent = errText || "加载失败";
      statusEl.className = "jd-ship-addr-counter is-err";
      return;
    }
    statusEl.className = "jd-ship-addr-counter";
    statusEl.innerHTML =
      "您已创建 <span class=\"jd-ship-num-current\">" +
      escapeHtml(String(n)) +
      "</span> 个收货地址，最多可创建 <span class=\"jd-ship-num-max\">" +
      MAX_SHIP_ADDR +
      "</span> 个";
  }

  function bindShipAddrAddCap(count) {
    var full = count >= MAX_SHIP_ADDR;
    document.querySelectorAll(".jd-ship-addr-add-btn").forEach(function (a) {
      if (full) {
        a.classList.add("is-disabled");
        a.setAttribute("href", "#");
        a.setAttribute("aria-disabled", "true");
        a.title = "最多可创建 " + MAX_SHIP_ADDR + " 个收货地址";
      } else {
        a.classList.remove("is-disabled");
        a.setAttribute("href", "user-address-add.html");
        a.removeAttribute("aria-disabled");
        a.removeAttribute("title");
      }
    });
  }

  async function loadAddresses() {
    const statusEl = document.getElementById("uc-address-status");
    const listEl = document.getElementById("uc-address-list");
    if (!listEl) return;
    setShipAddrCounter(statusEl, 0, "loading", "");
    try {
      const res = await fetch(apiUrl("/api/address"), { headers: authHeaders() });
      if (res.status === 401) {
        redirectToLogin();
        return;
      }
      const parsed = await fetchJsonBody(res);
      if (!parsed.parseOk) {
        setShipAddrCounter(
          statusEl,
          0,
          "err",
          "HTTP " +
            res.status +
            "，响应非 JSON（网关未路由到 mall-address 或服务未启动？）" +
            (parsed.raw || "").replace(/\s+/g, " ").slice(0, 80)
        );
        listEl.innerHTML = "";
        bindShipAddrAddCap(0);
        return;
      }
      const body = parsed.body;
      if (!body || body.code !== 0) {
        setShipAddrCounter(
          statusEl,
          0,
          "err",
          (body && (body.message || body.msg)) || "加载地址失败（HTTP " + res.status + "）"
        );
        listEl.innerHTML = "";
        bindShipAddrAddCap(0);
        return;
      }
      const rows = Array.isArray(body.data) ? body.data : [];
      setShipAddrCounter(statusEl, rows.length, "ok", "");
      bindShipAddrAddCap(rows.length);
      if (!rows.length) {
        listEl.innerHTML =
          '<div class="jd-ship-addr-empty"><p>暂无收货地址，请点击「新增收货地址」添加；保存后即可在购物车下单。</p></div>';
        return;
      }
      listEl.innerHTML = rows
        .map(function (a) {
          const id = a.id != null ? a.id : "";
          const def = !!(a.defaultAddress != null ? a.defaultAddress : a.default_address);
          const name = ucStr(a.receiverName || a.receiver_name);
          const prov = ucStr(a.province);
          const city = ucStr(a.city);
          const dist = ucStr(a.district);
          const detail = ucStr(a.detailLine || a.detail_line);
          const phoneRaw = ucStr(a.phone);
          const region = prov + city + dist;
          const headTitle = escapeHtml((name + " " + prov).trim() || "收货地址");
          return (
            '<div class="jd-ship-addr-card" data-aid="' +
            ucEscAttr(String(id)) +
            '"><button type="button" class="jd-ship-addr-del" aria-label="删除">×</button><div class="jd-ship-addr-card-head"><span class="jd-ship-addr-head-title">' +
            headTitle +
            '</span><span class="jd-ship-addr-wrench" aria-hidden="true" title=""></span>' +
            (def ? '<span class="jd-ship-addr-badge-default">默认地址</span>' : "") +
            '</div><dl class="jd-ship-addr-dl"><dt>收货人</dt><dd>' +
            escapeHtml(name) +
            "</dd><dt>所在地区</dt><dd>" +
            escapeHtml(region) +
            "</dd><dt>地址</dt><dd>" +
            escapeHtml(detail) +
            "</dd><dt>手机</dt><dd>" +
            maskPhone(phoneRaw) +
            '</dd><dt>固定电话</dt><dd class="jd-ship-muted">—</dd><dt>电子邮箱</dt><dd class="jd-ship-muted">—</dd></dl><div class="jd-ship-addr-foot">' +
            (def
              ? ""
              : '<button type="button" class="jd-addr-link jd-addr-set-def">设为默认</button>') +
            '<a class="jd-addr-link" href="user-address-edit.html?id=' +
            ucEscAttr(String(id)) +
            '">编辑</a></div></div>'
          );
        })
        .join("");
      listEl.querySelectorAll(".jd-addr-set-def").forEach(function (btn) {
        btn.addEventListener("click", function () {
          const card = btn.closest(".jd-ship-addr-card");
          const aid = card && card.getAttribute("data-aid");
          if (aid) setDefaultAddress(aid);
        });
      });
      listEl.querySelectorAll(".jd-ship-addr-del").forEach(function (btn) {
        btn.addEventListener("click", function () {
          const card = btn.closest(".jd-ship-addr-card");
          const aid = card && card.getAttribute("data-aid");
          if (aid && window.confirm("确定删除该收货地址？")) deleteAddress(aid);
        });
      });
    } catch (e) {
      console.warn(e);
      setShipAddrCounter(statusEl, 0, "err", "无法连接地址服务，请确认 mall-address 已注册 Nacos");
      listEl.innerHTML = "";
      bindShipAddrAddCap(0);
    }
  }

  function ucStr(v) {
    return v == null ? "" : String(v);
  }

  function ucEscAttr(s) {
    return String(s).replace(/"/g, "&quot;");
  }

  async function setDefaultAddress(id) {
    try {
      const res = await fetch(apiUrl("/api/address/" + id + "/default"), {
        method: "PUT",
        headers: authHeaders(),
      });
      if (res.status === 401) {
        redirectToLogin();
        return;
      }
      const parsed = await fetchJsonBody(res);
      if (!parsed.parseOk) {
        window.alert("HTTP " + res.status + "，响应非 JSON，请打开控制台查看详情");
        return;
      }
      const body = parsed.body;
      if (!body || body.code !== 0) {
        window.alert((body && (body.message || body.msg)) || "设置失败（HTTP " + res.status + "）");
        return;
      }
      loadAddresses();
    } catch (e) {
      console.warn(e);
      window.alert("请求失败");
    }
  }

  async function deleteAddress(id) {
    try {
      const res = await fetch(apiUrl("/api/address/" + id), {
        method: "DELETE",
        headers: authHeaders(),
      });
      if (res.status === 401) {
        redirectToLogin();
        return;
      }
      const parsed = await fetchJsonBody(res);
      if (!parsed.parseOk) {
        window.alert("HTTP " + res.status + "，响应非 JSON，请打开控制台查看详情");
        return;
      }
      const body = parsed.body;
      if (!body || body.code !== 0) {
        window.alert((body && (body.message || body.msg)) || "删除失败（HTTP " + res.status + "）");
        return;
      }
      loadAddresses();
    } catch (e) {
      console.warn(e);
      window.alert("请求失败");
    }
  }

  function parseHash() {
    const h = (window.location.hash || "").replace(/^#/, "").trim();
    if (h === "account" || h === "address" || h === "favorites" || h === "orders") {
      return h;
    }
    return "orders";
  }

  function bindNav() {
    const nav = document.getElementById("uc-nav");
    if (!nav) return;
    nav.querySelectorAll("a.uc-nav-item").forEach(function (a) {
      a.addEventListener("click", function (e) {
        const panel = a.getAttribute("data-panel");
        if (!panel) return;
        showPanel(panel);
      });
    });
    window.addEventListener("hashchange", function () {
      showPanel(parseHash());
    });
  }

  async function loadMe() {
    const username = sessionStorage.getItem("mall_username") || "";
    const brief = document.getElementById("uc-header-brief");
    if (brief) {
      brief.textContent = username ? "你好，" + username : "";
    }
    const ddUser = document.getElementById("uc-account-username");
    const ddNick = document.getElementById("uc-account-nickname");
    const ddId = document.getElementById("uc-account-userid");
    const ddRole = document.getElementById("uc-account-role");
    if (ddUser) ddUser.textContent = username || "—";
    try {
      const res = await fetch(apiUrl("/auth/me"), { headers: authHeaders() });
      const body = await res.json();
      if (body && body.code === 0 && body.data) {
        const d = body.data;
        if (ddUser) ddUser.textContent = d.username != null ? String(d.username) : username;
        if (ddNick) ddNick.textContent = d.nickname != null ? String(d.nickname) : "—";
        if (ddId) ddId.textContent = d.id != null ? String(d.id) : "—";
        if (ddRole) ddRole.textContent = d.role != null ? String(d.role) : "—";
      }
    } catch (e) {
      console.warn(e);
    }
  }

  function bindLogout() {
    const btn = document.getElementById("uc-btn-logout");
    if (!btn) return;
    btn.hidden = false;
    btn.addEventListener("click", function () {
      sessionStorage.removeItem("mall_access_token");
      sessionStorage.removeItem("mall_username");
      window.location.href = "index.html";
    });
  }

  const addrPanel = document.getElementById("uc-panel-address");
  if (addrPanel) {
    addrPanel.addEventListener("click", function (e) {
      var a = e.target.closest(".jd-ship-addr-add-btn");
      if (a && a.classList.contains("is-disabled")) {
        e.preventDefault();
        window.alert("最多可创建 " + MAX_SHIP_ADDR + " 个收货地址");
      }
    });
  }

  if (!getAccessToken()) {
    redirectToLogin();
    return;
  }

  try {
    var sp = new URLSearchParams(window.location.search || "");
    if (sp.get("payOrder")) {
      orderState.tab = "pending";
      orderState.page = 1;
      var path = window.location.pathname || "";
      var hash = window.location.hash || "#orders";
      if (window.history && window.history.replaceState) {
        window.history.replaceState(null, "", path + hash);
      }
    }
  } catch (e0) {
    console.warn(e0);
  }

  bindNav();
  bindOrderCenterOnce();
  bindLogout();
  showPanel(parseHash());
  loadMe();
})();
