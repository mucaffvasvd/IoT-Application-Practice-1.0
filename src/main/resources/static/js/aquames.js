/* AquaMES 前端公共工具：AJAX 封装、Toast、转义、分页、模态框 */
window.AquaMES = (function ($) {
    'use strict';

    // 为所有同源 AJAX 写请求自动附加 CSRF 请求头（页面 head 中输出 meta[name="_csrf"]）
    $(document).ajaxSend(function (event, xhr, settings) {
        var method = (settings.type || 'GET').toUpperCase();
        if (method === 'GET' || method === 'HEAD' || method === 'OPTIONS' || settings.crossDomain) {
            return;
        }
        var token = $('meta[name="_csrf"]').attr('content');
        if (token) {
            xhr.setRequestHeader('X-CSRF-TOKEN', token);
        }
    });

    function ensureToastContainer() {
        var $c = $('#aq-toast-container');
        if ($c.length === 0) {
            $c = $('<div id="aq-toast-container"></div>').appendTo('body');
        }
        return $c;
    }

    function toast(message, type) {
        type = type || 'info';
        var cls = 'text-bg-' + type;
        var icon = type === 'success' ? 'bi-check-circle' : (type === 'danger' ? 'bi-exclamation-circle' : 'bi-info-circle');
        var $el = $('<div class="toast align-items-center ' + cls + ' border-0" role="alert" aria-live="assertive" aria-atomic="true">' +
            '<div class="d-flex">' +
            '<div class="toast-body"><i class="bi ' + icon + ' me-1"></i>' + escapeHtml(message || '') + '</div>' +
            '<button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="关闭"></button>' +
            '</div></div>');
        ensureToastContainer().append($el);
        var t = new bootstrap.Toast($el[0], { delay: 2600 });
        $el.on('hidden.bs.toast', function () { $el.remove(); });
        t.show();
    }

    function handleFailure(xhr) {
        var res = xhr.responseJSON;
        var msg = (res && res.message) || ('请求失败（HTTP ' + xhr.status + '）');
        toast(msg, 'danger');
        if (xhr.status === 401 || (res && res.code === 401)) {
            setTimeout(function () { window.location.href = '/login'; }, 900);
        }
    }

    function bind(xhr, onSuccess) {
        xhr.done(function (res) {
            if (res && res.code === 200) {
                if (onSuccess) {
                    onSuccess(res.data, res);
                }
            } else {
                toast((res && res.message) || '操作失败', 'danger');
                if (res && res.code === 401) {
                    setTimeout(function () { window.location.href = '/login'; }, 900);
                }
            }
        }).fail(handleFailure);
        return xhr;
    }

    function get(url, data, onSuccess) {
        return bind($.ajax({ url: url, type: 'GET', data: data || {}, dataType: 'json' }), onSuccess);
    }

    function postJson(url, data, onSuccess) {
        return bind($.ajax({
            url: url,
            type: 'POST',
            contentType: 'application/json;charset=UTF-8',
            data: JSON.stringify(data || {}),
            dataType: 'json'
        }), onSuccess);
    }

    function postForm(url, data, onSuccess) {
        return bind($.ajax({
            url: url,
            type: 'POST',
            data: data || {},
            dataType: 'json'
        }), onSuccess);
    }

    function escapeHtml(value) {
        if (value === null || value === undefined) {
            return '';
        }
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function formatDateTime(value) {
        if (!value) {
            return '-';
        }
        var s = String(value).replace('T', ' ');
        return s.length > 19 ? s.substring(0, 19) : s;
    }

    function showModal(id) {
        var el = document.getElementById(id);
        if (el) {
            bootstrap.Modal.getOrCreateInstance(el).show();
        }
    }

    function hideModal(id) {
        var el = document.getElementById(id);
        if (el) {
            bootstrap.Modal.getOrCreateInstance(el).hide();
        }
    }

    /**
     * 渲染分页条：page 为 PageResult{total,pageNum,pageSize,list}；$el 为分页容器；onPage 接收页码
     */
    function renderPagination($el, page, onPage) {
        var total = page.total || 0;
        var pageNum = page.pageNum || 1;
        var pageSize = page.pageSize || 10;
        var totalPages = Math.max(1, Math.ceil(total / pageSize));
        if (total === 0) {
            $el.empty();
            return;
        }
        var start = Math.max(1, pageNum - 2);
        var end = Math.min(totalPages, start + 4);
        start = Math.max(1, end - 4);
        var html = '<ul class="pagination pagination-sm mb-0">';
        html += '<li class="page-item ' + (pageNum <= 1 ? 'disabled' : '') + '"><a class="page-link" href="javascript:void(0)" data-page="' + (pageNum - 1) + '">上一页</a></li>';
        for (var i = start; i <= end; i++) {
            html += '<li class="page-item ' + (i === pageNum ? 'active' : '') + '"><a class="page-link" href="javascript:void(0)" data-page="' + i + '">' + i + '</a></li>';
        }
        html += '<li class="page-item ' + (pageNum >= totalPages ? 'disabled' : '') + '"><a class="page-link" href="javascript:void(0)" data-page="' + (pageNum + 1) + '">下一页</a></li>';
        html += '</ul>';
        $el.html(html);
        $el.off('click.aq').on('click.aq', 'a.page-link', function (e) {
            e.preventDefault();
            var p = parseInt($(this).attr('data-page'), 10);
            if (!p || p < 1 || p > totalPages || p === pageNum) {
                return;
            }
            onPage(p);
        });
    }

    function confirmAction(message, onOk) {
        if (window.confirm(message)) {
            onOk();
        }
    }

    /* ---------------- 数据字典辅助（内存缓存，同页只请求一次） ---------------- */
    var dictCache = {};
    var dictPending = {};

    /**
     * 加载字典项：loadDict(dictType, cb, force)。cb 接收 [{dictLabel, dictValue, cssClass, ...}]。
     */
    function loadDict(dictType, cb, force) {
        if (!dictType) {
            if (cb) { cb([]); }
            return;
        }
        if (!force && dictCache[dictType]) {
            if (cb) { cb(dictCache[dictType]); }
            return;
        }
        if (!force && dictPending[dictType]) {
            dictPending[dictType].push(cb);
            return;
        }
        dictPending[dictType] = cb ? [cb] : [];
        get('/api/system/dict/data', { dictType: dictType }, function (list) {
            dictCache[dictType] = list || [];
            var cbs = dictPending[dictType] || [];
            delete dictPending[dictType];
            $.each(cbs, function (i, fn) { if (fn) { fn(dictCache[dictType]); } });
        });
    }

    /** 取字典项数组（可能为空数组，需先 loadDict） */
    function dictItems(dictType) {
        return dictCache[dictType] || [];
    }

    /** 取字典文本：dictLabel('org_type', 1) -> 企业 */
    function dictLabel(dictType, value) {
        if (value === null || value === undefined || value === '') {
            return '';
        }
        var items = dictCache[dictType] || [];
        var target = String(value);
        for (var i = 0; i < items.length; i++) {
            if (String(items[i].dictValue) === target) {
                return items[i].dictLabel;
            }
        }
        return target;
    }

    /** 使用字典填充下拉框：fillDictSelect($sel, dictType, selectedValue, placeholder) */
    function fillDictSelect($sel, dictType, selectedValue, placeholder) {
        var items = dictCache[dictType] || [];
        var html = '';
        if (placeholder !== undefined && placeholder !== null) {
            html += '<option value="">' + escapeHtml(placeholder) + '</option>';
        }
        var target = selectedValue === null || selectedValue === undefined ? '' : String(selectedValue);
        $.each(items, function (i, d) {
            var v = String(d.dictValue);
            html += '<option value="' + escapeHtml(v) + '"' + (v === target ? ' selected' : '') + '>'
                + escapeHtml(d.dictLabel) + '</option>';
        });
        $sel.html(html);
    }

    return {
        toast: toast,
        get: get,
        postJson: postJson,
        postForm: postForm,
        escapeHtml: escapeHtml,
        formatDateTime: formatDateTime,
        showModal: showModal,
        hideModal: hideModal,
        renderPagination: renderPagination,
        confirmAction: confirmAction,
        loadDict: loadDict,
        dictItems: dictItems,
        dictLabel: dictLabel,
        fillDictSelect: fillDictSelect,
        dictCache: dictCache
    };
})(jQuery);
