/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
(function (win, doc) {
  'use strict';

  var ENDPOINT_META = 'jquick-interact-endpoint';
  var CSRF_META = 'jquick-csrf';
  var SESSION_META = 'jquick-session';
  var ALLOWED_TAGS = {
    DIV: 1, SPAN: 1, P: 1, H1: 1, H2: 1, H3: 1, H4: 1, H5: 1, H6: 1,
    TABLE: 1, THEAD: 1, TBODY: 1, TR: 1, TH: 1, TD: 1, UL: 1, OL: 1, LI: 1,
    A: 1, IMG: 1, BR: 1, STRONG: 1, EM: 1, B: 1, I: 1, BUTTON: 1,
    LABEL: 1, SELECT: 1, OPTION: 1, INPUT: 1
  };
  var ALLOWED_ATTRS = {
    id: 1, class: 1, title: 1, href: 1, src: 1, alt: 1,
    value: 1, type: 1, name: 1, checked: 1, disabled: 1
  };

  function meta(name) {
    var node = doc.getElementsByTagName('meta');
    var index;
    for (index = 0; index < node.length; index++) {
      if (node[index].getAttribute('name') === name) {
        return node[index].getAttribute('content');
      }
    }
    return null;
  }

  function cookie(name) {
    var prefix = name + '=';
    var parts = doc.cookie ? doc.cookie.split(';') : [];
    var index;
    var part;
    for (index = 0; index < parts.length; index++) {
      part = parts[index].replace(/^\s+/, '');
      if (part.indexOf(prefix) === 0) {
        return decodeURIComponent(part.substring(prefix.length));
      }
    }
    return null;
  }

  function escapeHtml(value) {
    var text = value === null || value === undefined ? '' : String(value);
    return text.replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function safeUrl(value) {
    var text = value === null || value === undefined ? '' : String(value).replace(/^\s+|\s+$/g, '');
    var lower = text.toLowerCase();
    if (lower.indexOf('javascript:') === 0 || lower.indexOf('data:') === 0 || lower.indexOf('vbscript:') === 0) {
      return '';
    }
    return text;
  }

  function sanitizeHtml(html) {
    if (!html || !win.DOMParser) {
      return '';
    }
    var parser = new win.DOMParser();
    var parsed = parser.parseFromString('<div id="jquick-root">' + html + '</div>', 'text/html');
    var root = parsed.getElementById('jquick-root');
    if (!root) {
      return '';
    }
    var output = doc.createElement('div');
    sanitizeNode(root, output);
    return output.innerHTML;
  }

  function sanitizeNode(source, target) {
    var child = source.firstChild;
    while (child) {
      if (child.nodeType === 3) {
        target.appendChild(doc.createTextNode(child.nodeValue));
      } else if (child.nodeType === 1 && ALLOWED_TAGS[child.tagName]) {
        var clean = doc.createElement(child.tagName.toLowerCase());
        copyAttributes(child, clean);
        if (child.tagName === 'INPUT') {
          clean.setAttribute('type', safeInputType(clean.getAttribute('type')));
        }
        sanitizeNode(child, clean);
        target.appendChild(clean);
      }
      child = child.nextSibling;
    }
  }

  function safeInputType(value) {
    if (value === 'checkbox' || value === 'radio' || value === 'text' || value === 'hidden') {
      return value;
    }
    return 'text';
  }

  function copyAttributes(source, target) {
    var attributes = source.attributes;
    var index;
    var name;
    var value;
    for (index = 0; index < attributes.length; index++) {
      name = attributes[index].name.toLowerCase();
      if (!ALLOWED_ATTRS[name]) {
        continue;
      }
      value = attributes[index].value;
      if (name === 'href' || name === 'src') {
        value = safeUrl(value);
        if (!value) {
          continue;
        }
      }
      if (name === 'checked' || name === 'disabled') {
        target.setAttribute(name, name);
      } else {
        target.setAttribute(name, value);
      }
    }
  }

  function endpoint() {
    return meta(ENDPOINT_META) || '/jquick/interact';
  }

  function traceId() {
    return String(Date.now()) + '-' + String(Math.floor(Math.random() * 1000000000));
  }

  function readParams(node) {
    var raw = node.getAttribute('data-jquick-params');
    var params = {};
    if (!raw) {
      return params;
    }
    try {
      params = JSON.parse(raw) || {};
    } catch (failure) {
      params = {};
    }
    return params;
  }

  function payloadOf(node) {
    var params = readParams(node);
    var value = node.value === undefined ? null : node.value;
    if (value !== null && params.value === undefined) {
      params.value = value;
    }
    return {
      type: node.getAttribute('data-jquick-type') || 'refresh',
      targetId: node.getAttribute('data-jquick-target') || node.id,
      sourceCanvasId: node.getAttribute('data-jquick-canvas') || null,
      canvasVersion: Number(node.getAttribute('data-jquick-version') || 0),
      traceId: traceId(),
      params: params
    };
  }

  function buildFallbackUrl(payload) {
    var query = 'jquickInteraction=' + encodeURIComponent(JSON.stringify(payload));
    var path = endpoint();
    return path.indexOf('?') >= 0 ? path + '&' + query : path + '?' + query;
  }

  function findTarget(id) {
    if (!id) {
      return null;
    }
    return doc.getElementById(id) || doc.querySelector('[data-jquick-element="' + id + '"]');
  }

  function applyState(state) {
    if (!state || !win.JQuickInteractState) {
      return;
    }
    var keys = Object.keys(state);
    var index;
    for (index = 0; index < keys.length; index++) {
      win.JQuickInteractState[keys[index]] = state[keys[index]];
    }
  }

  function apply(result, payload) {
    if (!result) {
      win.location.assign(buildFallbackUrl(payload));
      return;
    }
    if (result.redirectUrl) {
      var redirect = safeUrl(result.redirectUrl);
      if (redirect) {
        win.location.assign(redirect);
      }
      return;
    }
    var target = findTarget(payload.targetId);
    var html = result.html || result.fragment;
    if (target && html) {
      target.innerHTML = sanitizeHtml(html);
    }
    applyState(result.stateUpdates);
    if (result.status === 'REFRESH') {
      win.location.reload();
    }
  }

  function send(payload) {
    var request = new win.XMLHttpRequest();
    var csrf = meta(CSRF_META) || cookie('jquick_csrf');
    var session = meta(SESSION_META) || cookie('jquick_session');
    request.open('POST', endpoint(), true);
    request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
    request.setRequestHeader('Accept', 'application/json');
    if (csrf) {
      request.setRequestHeader('X-JQuick-CSRF', csrf);
    }
    if (session) {
      request.setRequestHeader('X-JQuick-Session', session);
    }
    request.onreadystatechange = function () {
      if (request.readyState !== 4) {
        return;
      }
      if (request.status < 200 || request.status >= 300) {
        win.location.assign(buildFallbackUrl(payload));
        return;
      }
      var result = null;
      try {
        result = JSON.parse(request.responseText);
      } catch (failure) {
        result = null;
      }
      apply(result, payload);
    };
    request.onerror = function () {
      win.location.assign(buildFallbackUrl(payload));
    };
    request.send(JSON.stringify(payload));
  }

  function onClick(event) {
    var node = event.target || event.srcElement;
    while (node && node !== doc.body) {
      if (node.getAttribute && node.getAttribute('data-jquick-interact') !== null) {
        event.preventDefault();
        send(payloadOf(node));
        return;
      }
      node = node.parentNode;
    }
  }

  function onChange(event) {
    var node = event.target || event.srcElement;
    if (node && node.getAttribute && node.getAttribute('data-jquick-interact') !== null) {
      send(payloadOf(node));
    }
  }

  function bind() {
    doc.addEventListener('click', onClick, true);
    doc.addEventListener('change', onChange, true);
  }

  win.JQuickInteract = {
    bind: bind,
    send: send,
    payloadOf: payloadOf,
    buildFallbackUrl: buildFallbackUrl,
    sanitizeHtml: sanitizeHtml,
    escapeHtml: escapeHtml
  };

  bind();
}(window, document));
