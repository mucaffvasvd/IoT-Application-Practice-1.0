/* 工单进度统计（9100）页面脚本 */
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

    function dictBadge(dictType, value) {
        var label = AquaMES.dictLabel(dictType, value) || (value === null || value === undefined ? '-' : String(value));
        var cls = 'text-bg-light border';
        var items = AquaMES.dictItems(dictType) || [];
        for (var i = 0; i < items.length; i++) {
            if (String(items[i].dictValue) === String(value) && items[i].cssClass) {
                cls = items[i].cssClass;
                break;
            }
        }
        return '<span class="badge ' + AquaMES.escapeHtml(cls) + '">' + AquaMES.escapeHtml(label) + '</span>';
    }

    function params(withPage) {
        var p = {
            woNo: $('#q-woNo').val().trim(),
            orderNo: $('#q-orderNo').val().trim(),
            productName: $('#q-productName').val().trim(),
            woStatus: $('#q-woStatus').val()
        };
        if (withPage) {
            p.pageNum = state.pageNum;
            p.pageSize = state.pageSize;
        }
        return p;
    }

    function loadSummary() {
        AquaMES.get('/api/statistics/wo-progress/summary', params(false), function (s) {
            s = s || {};
            $('#kpi-total').text(s.totalWo !== undefined ? s.totalWo : '-');
            $('#kpi-producing').text(s.producingCount !== undefined ? s.producingCount : '-');
            $('#kpi-completed').text(s.completedCount !== undefined ? s.completedCount : '-');
            $('#kpi-plan').text(s.totalPlanQty !== undefined ? s.totalPlanQty : '-');
            $('#kpi-finished').text(s.totalFinishedQty !== undefined ? s.totalFinishedQty : '-');
            $('#kpi-avg').text(s.avgProgress !== null && s.avgProgress !== undefined ? Number(s.avgProgress).toFixed(2) + '%' : '-');
        });
    }

    function renderChart(list) {
        if (!window.echarts) { return; }
        if (!state.chart) {
            state.chart = echarts.init(document.getElementById('wo-progress-chart'));
        }
        if (!list || list.length === 0) {
            state.chart.clear();
            state.chart.setOption({
                title: { text: '暂无工单进度数据', left: 'center', top: 'middle', textStyle: { color: '#9ca3af', fontSize: 14, fontWeight: 'normal' } }
            });
            return;
        }
        var names = [], values = [], plans = [], finished = [];
        $.each(list, function (i, r) {
            names.push(r.woNo);
            values.push(num(r.progressRate));
            plans.push(num(r.planQty));
            finished.push(num(r.finishedQty));
        });
        state.chart.setOption({
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'shadow' },
                formatter: function (ps) {
                    var r = list[ps[0].dataIndex];
                    return '<b>' + AquaMES.escapeHtml(r.woNo) + '</b><br/>'
                        + '订单：' + AquaMES.escapeHtml(r.orderNo) + '<br/>'
                        + '产品：' + AquaMES.escapeHtml(r.productName) + '<br/>'
                        + '计划 ' + r.planQty + ' / 完工 ' + r.finishedQty + ' / 合格 ' + r.qualifiedQty + '<br/>'
                        + '完工率：<b>' + Number(r.progressRate).toFixed(2) + '%</b>，工序 ' + r.processDone + '/' + r.processTotal;
                }
            },
            legend: { data: ['完工率', '计划数量', '完工数量'], top: 0 },
            grid: { left: 50, right: 50, top: 36, bottom: 40 },
            xAxis: { type: 'category', data: names },
            yAxis: [
                { type: 'value', name: '完工率(%)', min: 0, max: 100 },
                { type: 'value', name: '数量', splitLine: { show: false } }
            ],
            series: [
                {
                    name: '完工率', type: 'bar', barMaxWidth: 32, yAxisIndex: 0, data: values,
                    label: { show: true, position: 'top', formatter: '{c}%', fontSize: 11 },
                    itemStyle: { color: '#0d6efd', borderRadius: [4, 4, 0, 0] }
                },
                {
                    name: '计划数量', type: 'line', yAxisIndex: 1, data: plans, symbolSize: 6,
                    lineStyle: { type: 'dashed', color: '#9ca3af' }, itemStyle: { color: '#9ca3af' }
                },
                {
                    name: '完工数量', type: 'line', yAxisIndex: 1, data: finished, symbolSize: 6,
                    lineStyle: { color: '#198754' }, itemStyle: { color: '#198754' }
                }
            ]
        }, true);
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/statistics/wo-progress/page', params(true), function (page) {
            var list = page.list || [];
            var html = '';
            if (list.length === 0) {
                html = '<tr><td colspan="11" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无工单进度数据</td></tr>';
            } else {
                $.each(list, function (i, r) {
                    var rate = num(r.progressRate);
                    var barCls = rate >= 100 ? 'bg-success' : (rate >= 50 ? 'bg-primary' : 'bg-warning');
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.woNo) + '</span></td>' +
                        '<td class="small">' + esc(r.orderNo) + '</td>' +
                        '<td>' + esc(r.productName) + '</td>' +
                        '<td class="text-end">' + esc(r.planQty) + '</td>' +
                        '<td class="text-end">' + esc(r.finishedQty) + '</td>' +
                        '<td class="text-end">' + esc(r.qualifiedQty) + '</td>' +
                        '<td><div class="d-flex align-items-center gap-2">' +
                        '<div class="progress flex-grow-1" style="height:8px;"><div class="progress-bar ' + barCls + '" style="width:' + Math.min(100, rate) + '%"></div></div>' +
                        '<span class="small fw-semibold" style="width:52px;text-align:right;">' + rate.toFixed(2) + '%</span></div></td>' +
                        '<td>' + esc(r.processDone) + ' / ' + esc(r.processTotal) + '</td>' +
                        '<td>' + dictBadge('wo_status', r.woStatus) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.planEndTime) + '</td>' +
                        '<td><a class="btn btn-sm btn-outline-primary py-0" href="/statistics/trace?woNo=' + encodeURIComponent(r.woNo) + '"><i class="bi bi-search me-1"></i>追溯</a></td>' +
                        '</tr>';
                });
            }
            $('#wo-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#wo-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#wo-pager'), page, loadList);
            renderChart(list);
        });
    }

    function reload() {
        loadSummary();
        loadList(1);
    }

    $(function () {
        AquaMES.loadDict('wo_status', function () {
            AquaMES.fillDictSelect($('#q-woStatus'), 'wo_status', '', '全部');
            reload();
        });
        $('#btn-search').on('click', reload);
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            reload();
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); reload(); }
        });
        $(window).on('resize', function () {
            if (state.chart) { state.chart.resize(); }
        });
    });
})(jQuery);
