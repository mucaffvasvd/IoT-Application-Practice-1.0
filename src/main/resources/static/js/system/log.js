/* 操作日志页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {} };

    var bizMap = {
        0: { text: '其它', cls: 'text-bg-secondary' },
        1: { text: '新增', cls: 'text-bg-success' },
        2: { text: '修改', cls: 'text-bg-primary' },
        3: { text: '删除', cls: 'text-bg-danger' },
        4: { text: '授权', cls: 'text-bg-warning' },
        5: { text: '出库', cls: 'text-bg-info' }
    };

    function queryParams() {
        return {
            title: $('#q-title').val().trim(),
            operName: $('#q-operName').val().trim(),
            businessType: $('#q-businessType').val(),
            status: $('#q-status').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        };
    }

    function loadLogs(pageNum) {
        if (pageNum) {
            state.pageNum = pageNum;
        }
        var p = queryParams();
        p.pageNum = state.pageNum;
        p.pageSize = state.pageSize;
        AquaMES.get('/api/system/log/page', p, function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="11" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无操作日志</td></tr>';
            } else {
                $.each(page.list, function (i, log) {
                    state.rows[log.operId] = log;
                    var biz = bizMap[log.businessType] || bizMap[0];
                    var statusBadge = log.status === 0
                        ? '<span class="badge text-bg-success">成功</span>'
                        : '<span class="badge text-bg-danger">失败</span>';
                    html += '<tr>' +
                        '<td class="text-muted">' + log.operId + '</td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(log.title) + '</td>' +
                        '<td><span class="badge ' + biz.cls + '">' + biz.text + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(log.operName || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(log.deptName || '-') + '</td>' +
                        '<td><span class="badge text-bg-light text-dark border">' + AquaMES.escapeHtml(log.requestMethod || '-') + '</span> ' +
                        '<span class="aq-ellipsis" title="' + AquaMES.escapeHtml(log.operUrl || '') + '">' + AquaMES.escapeHtml(log.operUrl || '-') + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(log.operIp || '-') + '</td>' +
                        '<td>' + statusBadge + '</td>' +
                        '<td>' + (log.costTime === null || log.costTime === undefined ? '-' : log.costTime) + '</td>' +
                        '<td class="text-muted">' + AquaMES.formatDateTime(log.operTime) + '</td>' +
                        '<td class="text-end aq-actions"><button class="btn btn-outline-primary btn-sm" data-act="detail" data-id="' + log.operId + '">详情</button></td>' +
                        '</tr>';
                });
            }
            $('#log-tbody').html(html);
            $('#log-total').text('共 ' + (page.total || 0) + ' 条日志');
            AquaMES.renderPagination($('#log-pager'), page, loadLogs);
        });
    }

    function pretty(value) {
        if (value === null || value === undefined || value === '') {
            return '-';
        }
        var text = String(value);
        var trimmed = text.trim();
        if ((trimmed.charAt(0) === '{' && trimmed.charAt(trimmed.length - 1) === '}') ||
            (trimmed.charAt(0) === '[' && trimmed.charAt(trimmed.length - 1) === ']')) {
            try {
                return JSON.stringify(JSON.parse(trimmed), null, 2);
            } catch (e) {
                return text;
            }
        }
        return text;
    }

    function showDetail(operId) {
        var log = state.rows[operId];
        if (!log) return;
        var biz = bizMap[log.businessType] || bizMap[0];
        $('#log-modal-title').text('操作日志详情 #' + log.operId);
        $('#log-operId').text(log.operId);
        $('#log-status').html(log.status === 0 ? '<span class="badge text-bg-success">成功</span>' : '<span class="badge text-bg-danger">失败</span>');
        $('#log-title').text(log.title || '-');
        $('#log-businessType').html('<span class="badge ' + biz.cls + '">' + biz.text + '</span>');
        $('#log-operName').text(log.operName || '-');
        $('#log-deptName').text(log.deptName || '-');
        $('#log-requestMethod').text(log.requestMethod || '-');
        $('#log-operIp').text(log.operIp || '-');
        $('#log-operUrl').text(log.operUrl || '-');
        $('#log-method').text(log.method || '-');
        $('#log-costTime').text(log.costTime === null || log.costTime === undefined ? 0 : log.costTime);
        $('#log-operTime').text(AquaMES.formatDateTime(log.operTime));
        $('#log-operParam').text(pretty(log.operParam));
        $('#log-jsonResult').text(pretty(log.jsonResult));
        if (log.errorMsg) {
            $('#log-error-wrap').show();
            $('#log-errorMsg').text(log.errorMsg);
        } else {
            $('#log-error-wrap').hide();
        }
        AquaMES.showModal('log-modal');
    }

    function exportCsv() {
        var p = queryParams();
        var qs = $.param(p);
        window.location.href = '/system/log/export' + (qs ? ('?' + qs) : '');
    }

    $(function () {
        loadLogs(1);

        $('#btn-search').on('click', function () { loadLogs(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadLogs(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                loadLogs(1);
            }
        });
        $('#log-tbody').on('click', 'button[data-act="detail"]', function () {
            showDetail(Number($(this).data('id')));
        });
        $('#btn-export').on('click', exportCsv);
    });
})(jQuery);
