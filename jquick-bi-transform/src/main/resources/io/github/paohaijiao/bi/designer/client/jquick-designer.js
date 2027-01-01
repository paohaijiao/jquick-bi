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

  var ENDPOINT_META = 'jquick-designer-endpoint';
  var CSRF_META = 'jquick-csrf';
  var SESSION_META = 'jquick-session';
  var ALLOWED_TAGS = {
    DIV: 1, SPAN: 1, P: 1, SECTION: 1, ARTICLE: 1, HEADER: 1, FOOTER: 1,
    TABLE: 1, THEAD: 1, TBODY: 1, TR: 1, TH: 1, TD: 1,
    UL: 1, OL: 1, LI: 1, H1: 1, H2: 1, H3: 1, H4: 1, H5: 1, H6: 1,
    IMG: 1, BR: 1, STRONG: 1, EM: 1, B: 1, I: 1, LABEL: 1
  };
  var ALLOWED_ATTRS = { id: 1, class: 1, title: 1, src: 1, alt: 1, 'data-id': 1 };

  var api = {};
  var active = null;

  function meta(name) {
    var nodes = doc.getElementsByTagName('meta');
    var i;
    for (i = 0; i < nodes.length; i++) {
      if (nodes[i].getAttribute('name') === name) {
        return nodes[i].getAttribute('content');
      }
    }
    return null;
  }

  function cookie(name) {
    var prefix = name + '=';
    var parts = doc.cookie ? doc.cookie.split(';') : [];
    var i;
    var part;
    for (i = 0; i < parts.length; i++) {
      part = parts[i].replace(/^\s+/, '');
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

  function numeric(value, fallback) {
    var parsed = parseFloat(value);
    return isFinite(parsed) ? parsed : fallback;
  }

  function toLogical(clientX, clientY, canvas) {
    var box = canvas.getBoundingClientRect();
    var scale = parseFloat(canvas.getAttribute('data-jquick-scale')) || 1;
    if (scale <= 0) {
      scale = 1;
    }
    var scrollLeft = canvas.scrollLeft || 0;
    var scrollTop = canvas.scrollTop || 0;
    return {
      x: Math.round((clientX - box.left + scrollLeft) / scale),
      y: Math.round((clientY - box.top + scrollTop) / scale)
    };
  }

  function newId(prefix) {
    var seed = new Date().getTime().toString(36);
    var random = Math.floor(Math.random() * 100000).toString(36);
    return (prefix || 'element') + '-' + seed + '-' + random;
  }

  function readMaterial(node) {
    return {
      elementType: node.getAttribute('data-element-type') || 'CUSTOM',
      tag: node.getAttribute('data-tag') || null,
      chartType: node.getAttribute('data-chart-type') || null,
      label: node.getAttribute('data-label') || node.textContent || 'element'
    };
  }

  function buildCreateCommand(canvas, material, point) {
    var properties = {};
    if (material.tag) {
      properties.tag = material.tag;
    }
    if (material.chartType) {
      properties.chartType = material.chartType;
    }
    properties.label = material.label;
    var element = {
      id: newId('element'),
      elementType: material.elementType,
      x: point.x,
      y: point.y,
      width: 240,
      height: 140,
      zIndex: 1,
      visible: true,
      locked: false,
      parentId: null,
      properties: properties,
      styleProperties: {},
      binding: null
    };
    return {
      id: newId('command'),
      commandType: 'CREATE',
      canvasId: canvas.getAttribute('data-canvas-id'),
      elementId: element.id,
      parentId: null,
      index: 0,
      beforeValue: {},
      afterValue: { element: element },
      canvasVersion: numeric(canvas.getAttribute('data-canvas-version'), 0),
      operator: cookie('jquick-user') || '',
      timestamp: new Date().getTime()
    };
  }

  function updateCommandPoint(command, point) {
    var element = command.afterValue.element;
    element.x = point.x;
    element.y = point.y;
  }

  function renderPreview(canvas, command) {
    if (!active || !active.preview) {
      return;
    }
    var element = command.afterValue.element;
    var scale = numeric(canvas.getAttribute('data-jquick-scale'), 1);
    if (scale <= 0) {
      scale = 1;
    }
    active.preview.textContent = element.properties.label || element.elementType;
    active.preview.style.left = (element.x * scale) + 'px';
    active.preview.style.top = (element.y * scale) + 'px';
    active.preview.style.width = (element.width * scale) + 'px';
    active.preview.style.height = (element.height * scale) + 'px';
    active.preview.style.display = 'block';
  }

  function clearPreview() {
    if (active && active.preview) {
      active.preview.style.display = 'none';
      active.preview.textContent = '';
    }
  }

  function sanitizeNode(source, target) {
    var child = source.firstChild;
    while (child) {
      if (child.nodeType === 3) {
        target.appendChild(doc.createTextNode(child.nodeValue));
      } else if (child.nodeType === 1 && ALLOWED_TAGS[child.tagName]) {
        var clean = doc.createElement(child.tagName.toLowerCase());
        var attributes = child.attributes;
        var i;
        var name;
        var value;
        for (i = 0; i < attributes.length; i++) {
          name = attributes[i].name;
          value = attributes[i].value;
          if (!ALLOWED_ATTRS[name]) {
            continue;
          }
          if ((name === 'src' || name === 'href') && !safeUrl(value)) {
            continue;
          }
          clean.setAttribute(name, value);
        }
        sanitizeNode(child, clean);
        target.appendChild(clean);
      }
      child = child.nextSibling;
    }
  }

  function sanitizeHtml(html) {
    if (!html || !win.DOMParser) {
      return doc.createDocumentFragment();
    }
    var parser = new win.DOMParser();
    var parsed = parser.parseFromString('<div id="jquick-designer-root">' + html + '</div>', 'text/html');
    var root = parsed.getElementById('jquick-designer-root');
    var output = doc.createDocumentFragment();
    if (!root) {
      return output;
    }
    sanitizeNode(root, output);
    return output;
  }

  function clearNode(node) {
    while (node.firstChild) {
      node.removeChild(node.firstChild);
    }
  }

  function replaceNodes(response) {
    var selector = response && response.selector;
    if (!selector) {
      return;
    }
    var target = doc.querySelector(selector);
    if (!target) {
      return;
    }
    var html = response.html || '';
    var nodes = response.nodes || [];
    var i;
    clearNode(target);
    if (html) {
      target.appendChild(sanitizeHtml(html));
      return;
    }
    for (i = 0; i < nodes.length; i++) {
      if (typeof nodes[i] === 'string') {
        target.appendChild(sanitizeHtml(nodes[i]));
      }
    }
  }

  function updateVersion(canvas, response) {
    var updates = response && response.stateUpdates;
    if (updates && updates.canvasVersion !== undefined) {
      canvas.setAttribute('data-canvas-version', String(updates.canvasVersion));
    }
  }

  function fallbackForm(command) {
    if (!doc.body) {
      return;
    }
    var form = doc.createElement('form');
    form.method = 'post';
    form.action = meta(ENDPOINT_META) || win.location.href;
    var input = doc.createElement('input');
    input.type = 'hidden';
    input.name = 'interaction';
    input.value = JSON.stringify({ type: 'edit', editCommand: command });
    form.appendChild(input);
    var submit = doc.createElement('button');
    submit.type = 'submit';
    submit.textContent = '提交编辑';
    form.appendChild(submit);
    form.style.display = 'none';
    doc.body.appendChild(form);
    form.submit();
  }

  function submit(canvas, command) {
    var endpoint = meta(ENDPOINT_META);
    var payload = { type: 'edit', editCommand: command };
    if (!endpoint || !win.XMLHttpRequest) {
      fallbackForm(command);
      return;
    }
    var request = new win.XMLHttpRequest();
    request.open('POST', endpoint, true);
    request.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
    var csrf = meta(CSRF_META);
    var session = cookie('jquick-session') || meta(SESSION_META);
    if (csrf) {
      request.setRequestHeader('X-CSRF-Token', csrf);
    }
    if (session) {
      request.setRequestHeader('X-Session-Id', session);
    }
    request.onreadystatechange = function () {
      if (request.readyState !== 4) {
        return;
      }
      clearPreview();
      if (request.status < 200 || request.status >= 300) {
        return;
      }
      var response = null;
      try {
        response = JSON.parse(request.responseText);
      } catch (error) {
        return;
      }
      replaceNodes(response);
      updateVersion(canvas, response);
    };
    request.send(JSON.stringify(payload));
  }

  function finish(canvas, event) {
    if (!active) {
      return;
    }
    var point = toLogical(event.clientX, event.clientY, canvas);
    updateCommandPoint(active.command, point);
    submit(canvas, active.command);
    active = null;
  }

  function onDragStart(canvas, event) {
    var material = event.target;
    if (!material || !material.getAttribute || !material.getAttribute('data-jquick-material')) {
      return;
    }
    var info = readMaterial(material);
    var point = toLogical(event.clientX, event.clientY, canvas);
    var command = buildCreateCommand(canvas, info, point);
    var preview = doc.createElement('div');
    preview.setAttribute('data-jquick-preview', 'true');
    preview.style.position = 'absolute';
    preview.style.display = 'none';
    preview.style.pointerEvents = 'none';
    canvas.appendChild(preview);
    active = { canvas: canvas, command: command, preview: preview };
    renderPreview(canvas, command);
    if (event.dataTransfer) {
      event.dataTransfer.effectAllowed = 'copy';
    }
  }

  function onDragOver(canvas, event) {
    if (!active) {
      return;
    }
    event.preventDefault();
    var point = toLogical(event.clientX, event.clientY, canvas);
    updateCommandPoint(active.command, point);
    renderPreview(canvas, active.command);
  }

  function onDrop(canvas, event) {
    if (!active) {
      return;
    }
    event.preventDefault();
    finish(canvas, event);
  }

  function bind(root) {
    var scope = root || doc;
    var materials = scope.querySelectorAll('[data-jquick-material]');
    var canvases = scope.querySelectorAll('[data-jquick-canvas]');
    var i;
    var j;
    var material;
    var canvas;
    for (i = 0; i < materials.length; i++) {
      material = materials[i];
      material.draggable = true;
      material.addEventListener('dragstart', function (event) {
        var target = doc.querySelector('[data-jquick-canvas]');
        if (target) {
          onDragStart(target, event);
        }
      });
    }
    for (j = 0; j < canvases.length; j++) {
      canvas = canvases[j];
      canvas.addEventListener('dragover', function (event) {
        onDragOver(this, event);
      });
      canvas.addEventListener('drop', function (event) {
        onDrop(this, event);
      });
    }
    api.canvas = function () {
      return doc.querySelector('[data-jquick-canvas]');
    };
    api.pending = function () {
      return active ? active.command : null;
    };
    api.escapeHtml = escapeHtml;
    api.toLogical = toLogical;
    api.submit = function (canvasNode, command) {
      submit(canvasNode, command);
    };
    return api;
  }

  api.bind = bind;
  api.escapeHtml = escapeHtml;
  api.toLogical = toLogical;
  api.sanitizeHtml = sanitizeHtml;
  api.fallbackForm = fallbackForm;

  win.JQuickDesigner = api;
}(window, document));
