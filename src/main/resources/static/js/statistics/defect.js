/* 残次品汇总（9400）页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, pieChart: null, barChart: null };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function num(v) {
        var n = Number(v);
        return isNaN(n) ? 0 : n;
    }

    function params(withPage) {
        var p = {
            woNo: $('#q-woNo').val().trim(),
            productName: $('#q-productName').val().trim(),
            processName: $('#q-processName').val().trim(),
            defectType: $('#q-defectType').val().trim()
        };
        if (withPage) {
            p.pageNum = state.pageNum;
            p.pageSize = state.pageSize;
        }
        return p;
    }

    function loadSummary() {
        AquaMES.get('/api/statistics/defect/summary', params(false), function (s) {
            s = s || {};
            $('#kpi-qty').text(s.totalDefectQty !== undefined ? s.totalDefectQty : '-');
            $('#kpi-records').text(s.recordCount !== undefined ? s.recordCount : '-');
            $('#kpi-wos').text(s.woCount !== undefined ? s.woCount : '-');
            $('#kpi-types').text(s.defectTypeCount !== undefined ? s.defectTypeCount : '-');
        });
    }

    function emptyOption(text) {
        return {
            title: { text: text, left: 'center', top: 'middle', textStyle: { color: '#9ca3af', fontSize: 14, fontWeight: 'normal' } }
        };
    }

    function renderCharts(list) {
        if (!window.echarts) { return; }
        if (!state.pieChart) {
            state.pieChart = echarts.init(document.getElementById('defect-chart'));
            state.barChart = echarts.init(document.getElementById('defect-bar-chart'));
        }
        if (!list || list.length === 0) {
            state.pieChart.clear();
            state.pieChart.setOption(emptyOption('暂无残次品数据'));
            state.barChart.clear();
            state.barChart.setOption(emptyOption('暂无残次品数据'));
            return;
        }
        var typeMap = {}, typeOrder = [];
        var barNames = [], barValues = [];
        $.each(list, function (i, r) {
            var t = r.defectType || '未分类';
            if (!typeMap[t]) { typeMap[t] = 0; typeOrder.push(t); }
            typeMap[t] += num(r.defectQtyTotal);
            barNames.push((r.woNo || '').slice(-6) + ' ' + (r.processName || '') + ' ' + t);
            barValues.push(num(r.defectQtyTotal));
        });
        var pieData = [];
        $.each(typeOrder, function (i, t) { pieData.push({ name: t, value: typeMap[t] }); });

        state.pieChart.setOption({
            tooltip: { trigger: 'item', formatter: '{b}：{c}（{d}%）' },
            legend: { bottom: 0 },
            series: [{
                name: '缺陷类型', type: 'pie', radius: ['42%', '68%'], center: ['50%', '46%'],
                avoidLabelOverlap: true,
                label: { formatter: '{b}\n{c}' },
                data: pieData,
                color: ['#dc3545', '#fd7e14', '#ffc107', '#6f42c1', '#20c997', '#0d6efd']
            }]
        }, true);

        state.barChart.setOption({
            tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
            grid: { left: 44, right: 24, top: 20, bottom: 72 },
            xAxis: { type: 'category', data: barNames, axisLabel: { interval: 0, rotate: 24, fontSize: 10 } },
            yAxis: { type: 'value', name: '残次数量', minInterval: 1 },
            series: [{
                name: '残次数量', type: 'bar', barMaxWidth: 30, data: barValues,
                label: { show: true, position: 'top', fontSize: 11 },
                itemStyle: { color: '#dc3545', borderRadius: [4, 4, 0, 0] }
            }]
        }, true);
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/statistics/defect/page', params(true), function (page) {
            var list = page.list || [];
            var html = '';
            if (list.length === 0) {
                html = '<tr><td colspan="7" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无残次品汇总数据</td></tr>';
            } else {
                $.each(list, function (i, r) {
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.woNo) + '</span></td>' +
                        '<td>' + esc(r.productName) + '</td>' +
                        '<td>' + esc(r.processName) + '</td>' +
                        '<td><span class="badge text-bg-danger">' + esc(r.defectType) + '</span></td>' +
                        '<td class="text-end fw-semibold text-danger">' + esc(r.defectQtyTotal) + '</td>' +
                        '<td class="text-end">' + esc(r.recordCount) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.latestReportTime) + '</td>' +
                        '</tr>';
                });
            }
            $('#defect-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#defect-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#defect-pager'), page, loadList);
            renderCharts(list);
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
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); reload(); }
        });
        $(window).on('resize', function () {
            if (state.pieChart) { state.pieChart.resize(); }
            if (state.barChart) { state.barChart.resize(); }
        });
    });
})(jQuery);
