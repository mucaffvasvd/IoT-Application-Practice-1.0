/* 人员绩效统计（9600）页面脚本 */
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

    function fmtQty(v) {
        if (v === null || v === undefined || v === '') { return '-'; }
        var n = Number(v);
        if (isNaN(n)) { return esc(v); }
        return n.toFixed(2).replace(/\.?0+$/, '');
    }

    function params() {
        return {
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val(),
            empKeyword: $('#q-empKeyword').val().trim(),
            orgId: $('#q-orgId').val() || null
        };
    }

    function loadOptions() {
        AquaMES.get('/api/base/org/options', {}, function (list) {
            var html = '<option value="">全部组织</option>';
            $.each(list || [], function (i, o) {
                if (o.orgType !== 3 && o.orgType !== 4) { return; }
                html += '<option value="' + o.orgId + '">' + AquaMES.escapeHtml(o.orgCode + ' - ' + o.orgName) + '</option>';
            });
            $('#q-orgId').html(html);
        });
    }

    function renderKpi(s) {
        s = s || {};
        $('#kpi-emp').text(s.empCount !== undefined ? s.empCount : '-');
        $('#kpi-working').text(s.workingCount !== undefined ? s.workingCount : '-');
        $('#kpi-hours').text(s.totalHours !== undefined ? Number(s.totalHours).toFixed(2) : '-');
        $('#kpi-yield').text(s.avgYield !== null && s.avgYield !== undefined ? Number(s.avgYield).toFixed(2) + '%' : '-');
        $('#kpi-total').text(s.totalPieces !== undefined ? s.totalPieces : '-');
        $('#kpi-good').text(s.goodPieces !== undefined ? s.goodPieces : '-');
        $('#kpi-defect').text(s.defectPieces !== undefined ? s.defectPieces : '-');
        $('#kpi-defect-qty').text(s.defectQty !== undefined ? fmtQty(s.defectQty) : '-');
    }

    function renderChart(rows) {
        if (!window.echarts) { return; }
        if (!state.chart) {
            state.chart = echarts.init(document.getElementById('performance-chart'));
        }
        if (!rows || rows.length === 0) {
            state.chart.clear();
            state.chart.setOption({
                title: { text: '暂无人员绩效数据', left: 'center', top: 'middle', textStyle: { color: '#9ca3af', fontSize: 14, fontWeight: 'normal' } }
            });
            return;
        }
        var names = [], total = [], good = [], defect = [];
        $.each(rows, function (i, r) {
            names.push(r.empName + '\n' + r.empNo);
            total.push(num(r.totalPieces));
            good.push(num(r.goodPieces));
            defect.push(num(r.defectPieces));
        });
        state.chart.setOption({
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'shadow' },
                formatter: function (ps) {
                    var r = rows[ps[0].dataIndex];
                    return '<b>' + AquaMES.escapeHtml(r.empName + '（' + r.empNo + '）') + '</b><br/>'
                        + '岗位：' + AquaMES.escapeHtml(r.post || '-') + '，组织：' + AquaMES.escapeHtml(r.orgName || '-') + '<br/>'
                        + '总片数：' + r.totalPieces + '，成品：' + r.goodPieces + '，残次：' + r.defectPieces + '<br/>'
                        + '成品率：' + (r.yieldRate === null || r.yieldRate === undefined ? '-' : Number(r.yieldRate).toFixed(2) + '%') + '<br/>'
                        + '上岗时长：' + fmtQty(r.attendanceHours) + ' h，在岗中：' + (r.workingCount > 0 ? '是' : '否');
                }
            },
            legend: { data: ['总片数', '成品片数', '残次片数'], top: 0 },
            grid: { left: 50, right: 24, top: 36, bottom: 56 },
            xAxis: { type: 'category', data: names, axisLabel: { interval: 0, fontSize: 10, lineHeight: 14 } },
            yAxis: { type: 'value', name: '片数' },
            series: [
                { name: '总片数', type: 'bar', barMaxWidth: 22, data: total, itemStyle: { color: '#0d6efd', borderRadius: [3, 3, 0, 0] } },
                { name: '成品片数', type: 'bar', barMaxWidth: 22, data: good, itemStyle: { color: '#198754', borderRadius: [3, 3, 0, 0] } },
                { name: '残次片数', type: 'bar', barMaxWidth: 22, data: defect, itemStyle: { color: '#dc3545', borderRadius: [3, 3, 0, 0] } }
            ]
        }, true);
    }

    function renderTable(rows) {
        var html = '';
        if (!rows || rows.length === 0) {
            html = '<tr><td colspan="12" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无人员绩效数据</td></tr>';
        } else {
            $.each(rows, function (i, r) {
                var hasRate = r.yieldRate !== null && r.yieldRate !== undefined;
                var rateHtml = hasRate
                    ? '<span class="fw-semibold">' + Number(r.yieldRate).toFixed(2) + '%</span>'
                    : '<span class="text-muted small">无报工</span>';
                var workingHtml = r.workingCount > 0
                    ? '<span class="badge text-bg-primary">' + r.workingCount + '</span>'
                    : '0';
                html += '<tr>' +
                    '<td><span class="aq-code">' + esc(r.empNo) + '</span></td>' +
                    '<td>' + esc(r.empName) + '</td>' +
                    '<td class="small">' + esc(r.post) + '</td>' +
                    '<td class="small">' + esc(r.orgName) + '</td>' +
                    '<td class="text-end">' + esc(r.attendanceCount) + '</td>' +
                    '<td class="text-end">' + workingHtml + '</td>' +
                    '<td class="text-end">' + fmtQty(r.attendanceHours) + '</td>' +
                    '<td class="text-end">' + esc(r.totalPieces) + '</td>' +
                    '<td class="text-end text-success">' + esc(r.goodPieces) + '</td>' +
                    '<td class="text-end text-danger">' + esc(r.defectPieces) + '</td>' +
                    '<td class="text-end">' + fmtQty(r.defectQty) + '</td>' +
                    '<td>' + rateHtml + '</td>' +
                    '</tr>';
            });
        }
        $('#performance-tbody').html(html);
    }

    function loadData() {
        AquaMES.get('/api/statistics/performance', params(), function (data) {
            data = data || {};
            var rows = data.list || [];
            renderKpi(data.summary || {});
            renderChart(rows);
            renderTable(rows);
            $('#performance-total').text('共 ' + rows.length + ' 名在册员工（按工号排序，不分页；无考勤/报工记录按 0 统计）');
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
