(function () {
  "use strict";
  const $ = (selector) => document.querySelector(selector);
  const menu = $(".menu-toggle");
  const sidebar = $("#sidebar");
  function closeMenu() {
    sidebar.classList.remove("open");
    menu.setAttribute("aria-expanded", "false");
  }
  menu.addEventListener("click", () => {
    const open = sidebar.classList.toggle("open");
    menu.setAttribute("aria-expanded", String(open));
  });
  sidebar.querySelectorAll("a").forEach(a => a.addEventListener("click", closeMenu));
  document.addEventListener("click", event => {
    if (!sidebar.contains(event.target) && !menu.contains(event.target)) closeMenu();
  });

  // Highlight Java without changing the original code copied by the reader.
  const token = /(\/\*[\s\S]*?\*\/|\/\/[^\n]*|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|\b(?:public|private|protected|class|abstract|extends|implements|static|final|void|boolean|int|float|double|long|new|return|if|else|for|while|switch|case|default|break|continue|import|package|throw|throws|try|catch|finally|true|false|null|super|this|enum|instanceof|synchronized)\b|\b\d+(?:\.\d+)?[fFdDlL]?\b)/g;
  document.querySelectorAll("pre code.java").forEach(code => {
    const original = code.textContent;
    const fragment = document.createDocumentFragment();
    let last = 0;
    for (const match of original.matchAll(token)) {
      fragment.append(document.createTextNode(original.slice(last, match.index)));
      const span = document.createElement("span");
      span.className = match[0].startsWith("//") || match[0].startsWith("/*") ? "com" :
        /^["']/.test(match[0]) ? "str" : /^\d/.test(match[0]) ? "num" : "kw";
      span.textContent = match[0];
      fragment.append(span);
      last = match.index + match[0].length;
    }
    fragment.append(document.createTextNode(original.slice(last)));
    code.replaceChildren(fragment);
  });
  document.querySelectorAll(".copy").forEach(button => {
    button.addEventListener("click", async () => {
      const code = button.closest("figure").querySelector("pre code");
      const original = code.textContent;
      let copied = false;
      if (navigator.clipboard && window.isSecureContext) {
        try { await navigator.clipboard.writeText(original); copied = true; } catch (_) {}
      }
      if (!copied) {
        const field = document.createElement("textarea");
        field.value = original;
        field.style.cssText = "position:fixed;left:-9999px;top:0";
        document.body.append(field);
        field.select();
        try { copied = document.execCommand("copy"); } catch (_) {}
        field.remove();
      }
      if (!copied) {
        const selection = window.getSelection();
        const range = document.createRange();
        range.selectNodeContents(code);
        selection.removeAllRanges();
        selection.addRange(range);
      }
      button.textContent = copied ? "Copied!" : "Selected";
      setTimeout(() => { button.textContent = "Copy"; }, 1800);
      button.focus({preventScroll:true});
    });
  });
  
  const dialog = $("#search-dialog"), input = $("#search-input"), results = $("#search-results");
  const index = (window.DOC_INDEX || []).map(item => {
    const parser = document.createElement("textarea");
    parser.innerHTML = item.text;
    return {...item, text: parser.value, title: item.title.replace(/&amp;/g, "&")};
  });
  function search() {
    const q = input.value.trim().toLowerCase();
    const terms = q.split(/\s+/).filter(Boolean);
    results.replaceChildren();
    if (!terms.length) {
      const message = document.createElement("p");
      message.className = "search-empty";
      message.textContent = "Search by class, method or topic.";
      results.append(message);
      return;
    }
    const matches = index.map(item => {
      const title = item.title.toLowerCase(), body = item.text.toLowerCase();
      if (!terms.every(t => (title+" "+item.page.toLowerCase()+" "+body).includes(t))) return null;
      const score = terms.reduce((n, t) => n + (title.includes(t) ? 8 : 0) +
        (item.page.toLowerCase().includes(t) ? 3 : 0) + (body.includes(t) ? 1 : 0), 0);
      return {item, score};
    }).filter(Boolean).sort((a,b) => b.score-a.score).slice(0, 24);
    if (!matches.length) {
      const message = document.createElement("p");
      message.className = "search-empty";
      message.textContent = "No matching topics. Try a shorter term.";
      results.append(message);
      return;
    }
    matches.forEach(({item}) => {
      const link = document.createElement("a");
      link.href = item.url;
      link.className = "result";
      const page = document.createElement("span");
      page.textContent = item.page;
      const title = document.createElement("strong");
      title.textContent = item.title;
      const snippet = document.createElement("small");
      const position = Math.max(0, item.text.toLowerCase().indexOf(terms[0])-45);
      snippet.textContent = item.text.slice(position, position+170);
      link.append(page, title, snippet);
      link.addEventListener("click", () => dialog.close());
      results.append(link);
    });
  }
  function openSearch() {
    closeMenu();
    if (!dialog.open) dialog.showModal();
    search();
    input.focus();
    input.select();
  }
  $(".search-open").addEventListener("click", openSearch);
  $(".search-close").addEventListener("click", () => dialog.close());
  input.addEventListener("input", search);
  input.addEventListener("keydown", event => {
    if (event.key === "ArrowDown") { event.preventDefault(); results.querySelector("a")?.focus(); }
    if (event.key === "Enter") { const first = results.querySelector("a"); if (first) first.click(); }
  });
  dialog.addEventListener("click", event => { if (event.target === dialog) dialog.close(); });
  document.addEventListener("keydown", event => {
    if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === "k") {
      event.preventDefault(); openSearch();
    } else if (event.key === "Escape") closeMenu();
  });
})();
