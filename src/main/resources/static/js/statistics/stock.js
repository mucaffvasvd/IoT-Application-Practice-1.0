/* 物料库存统计（9200）页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, chart: null };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function num(v) {
        var n = Number(v);
        return isNaN(n) ? 0 : n;
    }

    function fmtQty(v) {
        if (v === null || v === undefined || v === '') { return '-'; }
        var n = Number(v);
        if (isNaN(n)) { return esc(v); }
        return n.toFixed(2).replace(/\.?0+$/, '');
    }

    function params(withPage) {
        var p = {
            keyword: $('#q-keyword').val().trim(),
            stockFlag: $('#q-stockFlag').val()
        };
        if (withPage) {
            p.pageNum = state.pageNum;
            p.pageSize = state.pageSize;
        }
        return p;
    }

    function loadSummary() {
        AquaMES.get('/api/statistics/stock/summary', params(false), function (s) {
            s = s || {};
            $('#kpi-material').text(s.materialCount !== undefined ? s.materialCount : '-');
            $('#kpi-low').text(s.lowStockCount !== undefined ? s.lowStockCount : '-');
            $('#kpi-batch').text(s.batchCount !== undefined ? s.batchCount : '-');
        });
    }

    function renderChart(list) {
        if (!window.echarts) { return; }
        if (!state.chart) {
            state.chart = echarts.init(document.getElementById('stock-chart'));
        }
        if (!list || list.length === 0) {
            state.chart.clear();
            state.chart.setOption({
                title: { text: '暂无库存数据', left: 'center', top: 'middle', textStyle: { color: '#9ca3af', fontSize: 14, fontWeight: 'normal' } }
            });
            return;
        }
        var names = [], avail = [], safety = [];
        $.each(list, function (i, r) {
            names.push(r.materialName || r.materialCode);
            avail.push(num(r.totalAvailable));
            safety.push(num(r.safetyStock));
        });
        state.chart.setOption({
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'shadow' },
                formatter: function (ps) {
                    var r = list[ps[0].dataIndex];
                    return '<b>' + AquaMES.escapeHtml(r.materialCode + ' ' + r.materialName) + '</b><br/>'
                        + '单位：' + AquaMES.escapeHtml(r.unit || '-') + '<br/>'
                        + '可用库存：' + fmtQty(r.totalAvailable) + '<br/>'
                        + '安全库存：' + fmtQty(r.safetyStock) + '<br/>'
                        + '库存状态：' + AquaMES.escapeHtml(r.stockFlag || '-');
                }
            },
            legend: { data: ['可用库存', '安全库存'], top: 0 },
            grid: { left: 56, right: 24, top: 36, bottom: 40 },
            xAxis: { type: 'category', data: names, axisLabel: { interval: 0, fontSize: 11 } },
            yAxis: { type: 'value', name: '数量' },
            series: [
                {
                    name: '可用库存', type: 'bar', barMaxWidth: 28, data: avail,
                    itemStyle: { color: '#0d6efd', borderRadius: [4, 4, 0, 0] },
                    label: { show: true, position: 'top', fontSize: 10, formatter: function (p) { return fmtQty(p.value); } }
                },
                {
                    name: '安全库存', type: 'bar', barMaxWidth: 28, data: safety,
                    itemStyle: { color: '#f59f00', borderRadius: [4, 4, 0, 0] },
                    label: { show: true, position: 'top', fontSize: 10, formatter: function (p) { return fmtQty(p.value); } }
                }
            ]
        }, true);
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/statistics/stock/page', params(true), function (page) {
            var list = page.list || [];
            var html = '';
            if (list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无库存统计数据</td></tr>';
            } else {
                $.each(list, function (i, r) {
                    var low = r.stockFlag === '低于安全库存';
                    var flagHtml = '<span class="badge ' + (low ? 'text-bg-danger' : 'text-bg-success') + '">' + esc(r.stockFlag) + '</span>';
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.materialCode) + '</span></td>' +
                        '<td>' + esc(r.materialName) + '</td>' +
                        '<td class="small text-muted">' + esc(r.spec) + '</td>' +
                        '<td>' + esc(r.unit) + '</td>' +
                        '<td class="text-end">' + fmtQty(r.safetyStock) + '</td>' +
                        '<td class="text-end">' + esc(r.batchCount) + '</td>' +
                        '<td class="text-end fw-semibold ' + (low ? 'text-danger' : '') + '">' + fmtQty(r.totalAvailable) + '</td>' +
                        '<td class="small">' + (r.earliestInTime ? AquaMES.formatDateTime(r.earliestInTime) : '-') + '</td>' +
                        '<td class="small">' + esc(r.nearestExpiry) + '</td>' +
                        '<td>' + flagHtml + '</td>' +
                        '</tr>';
                });
            }
            $('#stock-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#stock-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#stock-pager'), page, loadList);
            renderChart(list);
        });
    }

    function reload() {
        loadSummary();
        loadList(1);
    }

    $(function () {
        reload();
        $('#btn-search').on('click', reload);
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            reload();
        });
        $('#q-stockFlag').on('change', reload);
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); reload(); }
        });
        $(window).on('resize', function () {
            if (state.chart) { state.chart.resize(); }
        });
    });
})(jQuery);
