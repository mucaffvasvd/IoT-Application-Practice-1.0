/* 库存流水页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10 };

    function bizBadge(type) {
        var text = AquaMES.dictLabel('inv_biz_type', type) || ('类型' + type);
        var cls = 'secondary';
        if (type === 1) { cls = 'success'; }
        else if (type === 2) { cls = 'danger'; }
        else if (type === 3) { cls = 'info'; }
        else if (type === 4) { cls = 'warning'; }
        return '<span class="badge text-bg-' + cls + '">' + AquaMES.escapeHtml(text) + '</span>';
    }

    function num(v) {
        if (v === null || v === undefined) { return ''; }
        return Number(v);
    }

    function filterParams() {
        return {
            transNo: $('#q-transNo').val().trim(),
            bizNo: $('#q-bizNo').val().trim(),
            keyword: $('#q-keyword').val().trim(),
            batchNo: $('#q-batchNo').val().trim(),
            bizType: $('#q-bizType').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        var data = filterParams();
        data.pageNum = state.pageNum;
        data.pageSize = state.pageSize;
        AquaMES.get('/api/inventory/transaction/page', data, function (page) {
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="11" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无库存流水</td></tr>';
            } else {
                $.each(page.list, function (i, t) {
                    var change = Number(t.qtyChange || 0);
                    var changeHtml = change > 0
                        ? '<span class="text-success fw-semibold">+' + change + '</span>'
                        : (change < 0 ? '<span class="text-danger fw-semibold">' + change + '</span>' : '0');
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(t.transNo) + '</span></td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(t.batchNo || '-') + '</span></td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(t.materialCode || '') + '</span> ' + AquaMES.escapeHtml(t.materialName || '') + '</td>' +
                        '<td>' + bizBadge(t.bizType) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(t.bizNo || '-') + '</td>' +
                        '<td>' + changeHtml + '</td>' +
                        '<td>' + num(t.qtyBalance) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(t.materialUnit || '-') + '</td>' +
                        '<td class="text-muted">' + AquaMES.formatDateTime(t.transTime) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(t.operatorName || '-') + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(t.remark || '-') + '</td>' +
                        '</tr>';
                });
            }
            $('#trans-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#trans-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#trans-pager'), page, loadList);
        });
    }

    function exportCsv() {
        var qs = $.param(filterParams());
        window.location.href = '/inventory/transaction/export' + (qs ? '?' + qs : '');
    }

    $(function () {
        AquaMES.loadDict('inv_biz_type', function () {
            AquaMES.fillDictSelect($('#q-bizType'), 'inv_biz_type', '', '全部');
            loadList(1);
        });

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-export').on('click', exportCsv);
    });
})(jQuery);
