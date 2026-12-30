/* 设备保养记录页面脚本（只读查询） */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10 };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function resultBadge(result) {
        var cls = 'text-bg-light border';
        if (result === '合格') { cls = 'text-bg-success'; }
        else if (result === '不合格') { cls = 'text-bg-danger'; }
        else if (result === '需复检') { cls = 'text-bg-warning'; }
        return '<span class="badge ' + cls + '">' + AquaMES.escapeHtml(result || '-') + '</span>';
    }

    function moneyText(v) {
        if (v === null || v === undefined || v === '') { return '-'; }
        var n = Number(v);
        return isNaN(n) ? esc(v) : n.toFixed(2);
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            equipmentKeyword: $('#q-equipmentKeyword').val().trim(),
            planName: $('#q-planName').val().trim(),
            executorName: $('#q-executorName').val().trim(),
            result: $('#q-result').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/equipment/record/page', params(), function (page) {
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="8" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无保养记录</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.equipmentCode) + '</span></td>' +
                        '<td class="fw-semibold">' + esc(r.equipmentName) + '</td>' +
                        '<td>' + (r.planName
                            ? esc(r.planName) + (r.cycleDays ? ' <span class="text-muted small">（周期 ' + esc(r.cycleDays) + ' 天）</span>' : '')
                            : '<span class="text-muted">临时保养</span>') + '</td>' +
                        '<td>' + esc(r.doneDate) + '</td>' +
                        '<td>' + (r.executorName
                            ? esc(r.executorName) + ' <span class="text-muted small">' + esc(r.executorNo || '') + '</span>'
                            : '<span class="text-muted">-</span>') + '</td>' +
                        '<td>' + resultBadge(r.result) + '</td>' +
                        '<td>' + moneyText(r.cost) + '</td>' +
                        '<td class="small text-muted">' + esc(r.remark) + '</td>' +
                        '</tr>';
                });
            }
            $('#record-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#record-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#record-pager'), page, loadList);
        });
    }

    $(function () {
        loadList(1);

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
    });
})(jQuery);
