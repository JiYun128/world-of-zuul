/* World of Zuul 网页前端：只负责渲染与请求，游戏规则全部在服务端。 */
(function () {
  "use strict";

  var logEl = document.getElementById("log");
  var formEl = document.getElementById("form");
  var inputEl = document.getElementById("input");
  var roomEl = document.getElementById("roomName");
  var exitsEl = document.getElementById("exits");
  var itemsEl = document.getElementById("items");
  var bagEl = document.getElementById("bag");
  var weightEl = document.getElementById("weight");
  var barEl = document.getElementById("barFill");
  var sendBtn = formEl.querySelector(".send");

  var sessionId = null;
  var over = false;

  function post(url, body) {
    return fetch(url, {
      method: "POST",
      headers: { "Content-Type": "text/plain; charset=utf-8" },
      body: body || ""
    }).then(function (response) {
      return response.json();
    });
  }


  function addCommand(text) {
    var div = document.createElement("div");
    div.className = "entry cmd";
    div.textContent = text;
    logEl.appendChild(div);
    logEl.scrollTop = logEl.scrollHeight;
  }

  function addOutput(text) {
    if (!text) { return; }
    var div = document.createElement("div");
    div.className = "entry";
    div.textContent = text;
    logEl.appendChild(div);
    logEl.scrollTop = logEl.scrollHeight;
  }


  function chip(label, command, cls) {
    var button = document.createElement("button");
    button.type = "button";
    button.className = "chip" + (cls ? " " + cls : "");
    button.textContent = label;
    button.addEventListener("click", function () {
      if (!over) { submit(command); }
    });
    return button;
  }

  function renderState(state) {
    roomEl.textContent = state.room || "—";

    exitsEl.innerHTML = "";
    if (state.dark) {
      var dark = document.createElement("span");
      dark.className = "empty";
      dark.textContent = "一片漆黑，需要光源";
      exitsEl.appendChild(dark);
    } else if (state.exits && state.exits.length) {
      state.exits.forEach(function (direction) {
        exitsEl.appendChild(chip("go " + direction, "go " + direction));
      });
    } else {
      exitsEl.appendChild(emptyNode("没有出口"));
    }

    itemsEl.innerHTML = "";
    if (state.dark) {
      itemsEl.appendChild(emptyNode("看不清地面"));
    } else if (state.items && state.items.length) {
      state.items.forEach(function (item) {
        itemsEl.appendChild(chip("拿到 " + item.name, "take " + item.name, "item"));
        if (item.name === "chest") {
          itemsEl.appendChild(chip("开启宝箱", "open chest", "item"));
        }
      });
    } else {
      itemsEl.appendChild(emptyNode("这里空无一物"));
    }

    bagEl.innerHTML = "";
    if (state.carrying && state.carrying.length) {
      state.carrying.forEach(function (item) {
        bagEl.appendChild(chip(item.name + " · " + item.weight + "kg", "drop " + item.name, "bag"));
      });
    } else {
      bagEl.appendChild(emptyNode("背包是空的"));
    }

    var used = state.weight || 0;
    var max = state.maxWeight || 10;
    weightEl.textContent = used + " / " + max + " kg";
    barEl.style.width = Math.min(100, Math.round((used / max) * 100)) + "%";
    barEl.className = used >= max ? "full" : "";

    if (state.finished) {
      lock(true, state.won);
    }
  }

  function emptyNode(text) {
    var span = document.createElement("span");
    span.className = "empty";
    span.textContent = text;
    return span;
  }

  function lock(isOver, won) {
    over = isOver;
    inputEl.disabled = isOver;
    sendBtn.disabled = isOver;
    if (isOver) {
      var banner = document.createElement("div");
      banner.className = "banner" + (won ? "" : " lose");
      banner.textContent = won
        ? "通关成功：你拿到了毕业证书。点击右上角可以重新开始。"
        : "本局结束：点击右上角可以重新开始。";
      logEl.appendChild(banner);
      logEl.scrollTop = logEl.scrollHeight;
    }
  }

  function submit(text) {
    if (!sessionId || over) { return; }
    text = (text || "").trim();
    if (!text) { return; }

    addCommand(text);
    inputEl.value = "";

    post("/api/command?session=" + encodeURIComponent(sessionId), text)
      .then(function (data) {
        if (!data.ok) {
          addOutput(data.error || "请求失败");
          return;
        }
        addOutput(data.output);
        if (data.state) { renderState(data.state); }
      })
      .catch(function () {
        addOutput("与服务器断开连接，请刷新页面重试。");
      });
  }

  function newGame() {
    logEl.innerHTML = "";
    over = false;
    inputEl.disabled = false;
    sendBtn.disabled = false;
    sessionId = null;

    post("/api/new")
      .then(function (data) {
        sessionId = data.sessionId;
        addOutput(data.output);
        renderState(data.state);
        inputEl.focus();
      })
      .catch(function () {
        addOutput("无法连接服务，请确认 WebServer 已启动。");
      });
  }

  formEl.addEventListener("submit", function (event) {
    event.preventDefault();
    submit(inputEl.value);
  });

  document.getElementById("newGame").addEventListener("click", newGame);
  document.getElementById("helpBtn").addEventListener("click", function () {
    submit("help");
  });

  window.addEventListener("keydown", function (event) {
    if (event.key === "/" && document.activeElement !== inputEl) {
      event.preventDefault();
      inputEl.focus();
    }
  });

  newGame();
}());
