/* 成品率统计（6400）页面脚本 */
(function ($) {
    'use strict';

    var state = { chart: null };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function num(v) {
        var n = Number(v);
        return isNaN(n) ? 0 : n;
    }

    function params() {
        return {
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val(),
            empId: $('#q-empId').val() || null,
            woId: $('#q-woId').val() || null
        };
    }

    function loadOptions() {
        AquaMES.get('/api/base/employee/options', {}, function (list) {
            var html = '<option value="">全部员工</option>';
            $.each(list || [], function (i, e) {
                if (e.status !== undefined && e.status !== 0) { return; }
                html += '<option value="' + e.empId + '">' + AquaMES.escapeHtml(e.empNo + ' - ' + e.empName) + '</option>';
            });
            $('#q-empId').html(html);
        });
        AquaMES.get('/api/production/options/workOrders', {}, function (list) {
            var html = '<option value="">全部工单</option>';
            $.each(list || [], function (i, w) {
                html += '<option value="' + w.woId + '">' + AquaMES.escapeHtml(w.woNo + ' - ' + (w.productName || '')) + '</option>';
            });
            $('#q-woId').html(html);
        });
    }

    function renderKpi(rows) {
        var total = 0, good = 0, defect = 0;
        $.each(rows, function (i, r) {
            total += num(r.totalPieces);
            good += num(r.goodPieces);
            defect += num(r.defectPieces);
        });
        $('#kpi-total').text(rows.length ? total : '-');
        $('#kpi-good').text(rows.length ? good : '-');
        $('#kpi-defect').text(rows.length ? defect : '-');
        $('#kpi-yield').text(total > 0 ? (good * 100 / total).toFixed(2) + '%' : '-');
    }

    function renderChart(rows) {
        if (!window.echarts) { return; }
        var el = document.getElementById('yield-chart');
        if (!state.chart) {
            state.chart = echarts.init(el);
        }
        if (!rows || rows.length === 0) {
            state.chart.clear();
            state.chart.setOption({
                title: { text: '暂无成品率数据', left: 'center', top: 'middle', textStyle: { color: '#9ca3af', fontSize: 14, fontWeight: 'normal' } }
            });
            return;
        }
        var names = [], values = [];
        $.each(rows, function (i, r) {
            names.push(r.empName + '\n' + (r.reportDate || '').substring(5) + ' ' + (r.woNo || '').slice(-6));
            values.push(num(r.yieldRate));
        });
        state.chart.setOption({
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'shadow' },
                formatter: function (ps) {
                    var r = rows[ps[0].dataIndex];
                    return '<b>' + AquaMES.escapeHtml(r.empName + '（' + r.empNo + '）') + '</b><br/>'
                        + '日期：' + AquaMES.escapeHtml(r.reportDate) + '<br/>'
                        + '工单：' + AquaMES.escapeHtml(r.woNo) + '<br/>'
                        + '总片数：' + r.totalPieces + '，成品：' + r.goodPieces + '，残次：' + r.defectPieces + '<br/>'
                        + '成品率：<b>' + Number(r.yieldRate).toFixed(2) + '%</b>';
                }
            },
            grid: { left: 50, right: 24, top: 30, bottom: 70 },
            xAxis: {
                type: 'category',
                data: names,
                axisLabel: { interval: 0, fontSize: 11, lineHeight: 15 }
            },
            yAxis: { type: 'value', name: '成品率(%)', min: 0, max: 100 },
            series: [{
                name: '成品率',
                type: 'bar',
                barMaxWidth: 36,
                data: values,
                label: { show: true, position: 'top', formatter: '{c}%', fontSize: 11 },
                itemStyle: {
                    borderRadius: [4, 4, 0, 0],
                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                        { offset: 0, color: '#4f9cf9' },
                        { offset: 1, color: '#0d6efd' }
                    ])
                }
            }]
        }, true);
    }

    function renderTable(rows) {
        var html = '';
        if (!rows || rows.length === 0) {
            html = '<tr><td colspan="8" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无成品率数据</td></tr>';
        } else {
            $.each(rows, function (i, r) {
                var rate = num(r.yieldRate);
                var barCls = rate >= 97 ? 'bg-success' : (rate >= 95 ? 'bg-primary' : 'bg-warning');
                html += '<tr>' +
                    '<td class="small">' + esc(r.reportDate) + '</td>' +
                    '<td><span class="aq-code">' + esc(r.empNo) + '</span></td>' +
                    '<td>' + esc(r.empName) + '</td>' +
                    '<td><span class="aq-code">' + esc(r.woNo) + '</span></td>' +
                    '<td class="text-end">' + esc(r.totalPieces) + '</td>' +
                    '<td class="text-end text-success">' + esc(r.goodPieces) + '</td>' +
                    '<td class="text-end text-danger">' + esc(r.defectPieces) + '</td>' +
                    '<td><div class="d-flex align-items-center gap-2">' +
                    '<div class="progress flex-grow-1" style="height:8px;min-width:70px;"><div class="progress-bar ' + barCls + '" style="width:' + Math.min(100, rate) + '%"></div></div>' +
                    '<span class="small fw-semibold" style="width:56px;text-align:right;">' + rate.toFixed(2) + '%</span></div></td>' +
                    '</tr>';
            });
        }
        $('#yield-tbody').html(html);
        $('#yield-total').text('共 ' + (rows ? rows.length : 0) + ' 条记录（按日期、工单、工号排序，不分页）');
    }

    function loadData() {
        AquaMES.get('/api/statistics/yield', params(), function (rows) {
            rows = rows || [];
            renderKpi(rows);
            renderChart(rows);
            renderTable(rows);
        });
    }

    $(function () {
        loadOptions();
        loadData();
        $('#btn-search').on('click', loadData);
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadData();
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadData(); }
        });
        $(window).on('resize', function () {
            if (state.chart) { state.chart.resize(); }
        });
    });
})(jQuery);
