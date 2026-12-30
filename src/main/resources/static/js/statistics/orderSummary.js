/* 订单工单汇总（9300）页面脚本 */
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
            orderNo: $('#q-orderNo').val().trim(),
            productName: $('#q-productName').val().trim(),
            orderStatus: $('#q-orderStatus').val()
        };
        if (withPage) {
            p.pageNum = state.pageNum;
            p.pageSize = state.pageSize;
        }
        return p;
    }

    function loadSummary() {
        AquaMES.get('/api/statistics/order-summary/summary', params(false), function (s) {
            s = s || {};
            $('#kpi-total').text(s.orderCount !== undefined ? s.orderCount : '-');
            $('#kpi-producing').text(s.producingCount !== undefined ? s.producingCount : '-');
            $('#kpi-completed').text(s.completedCount !== undefined ? s.completedCount : '-');
            $('#kpi-order-qty').text(s.totalOrderQty !== undefined ? s.totalOrderQty : '-');
            $('#kpi-finished').text(s.totalFinishedQty !== undefined ? s.totalFinishedQty : '-');
            $('#kpi-avg').text(s.avgProgress !== null && s.avgProgress !== undefined ? Number(s.avgProgress).toFixed(2) + '%' : '-');
        });
    }

    function renderChart(list) {
        if (!window.echarts) { return; }
        if (!state.chart) {
            state.chart = echarts.init(document.getElementById('order-chart'));
        }
        if (!list || list.length === 0) {
            state.chart.clear();
            state.chart.setOption({
                title: { text: '暂无订单汇总数据', left: 'center', top: 'middle', textStyle: { color: '#9ca3af', fontSize: 14, fontWeight: 'normal' } }
            });
            return;
        }
        var names = [], orderQty = [], finishedQty = [], progress = [];
        $.each(list, function (i, r) {
            names.push(r.orderNo);
            orderQty.push(num(r.orderQty));
            finishedQty.push(num(r.totalFinishedQty));
            progress.push(r.avgProgress === null || r.avgProgress === undefined ? '-' : num(r.avgProgress));
        });
        state.chart.setOption({
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'shadow' },
                formatter: function (ps) {
                    var r = list[ps[0].dataIndex];
                    return '<b>' + AquaMES.escapeHtml(r.orderNo) + '</b><br/>'
                        + '产品：' + AquaMES.escapeHtml(r.productName) + '<br/>'
                        + '状态：' + AquaMES.escapeHtml(AquaMES.dictLabel('order_status', r.orderStatus) || '-') + '<br/>'
                        + '订单数量：' + r.orderQty + '，计划合计：' + r.totalPlanQty + '，完工合计：' + r.totalFinishedQty + '<br/>'
                        + '工单数：' + r.woCount + '（有效 ' + r.activeWoCount + '）<br/>'
                        + '平均完工率：' + (r.avgProgress === null || r.avgProgress === undefined ? '-' : Number(r.avgProgress).toFixed(2) + '%');
                }
            },
            legend: { data: ['订单数量', '完工合计', '平均完工率'], top: 0 },
            grid: { left: 50, right: 56, top: 36, bottom: 40 },
            xAxis: { type: 'category', data: names },
            yAxis: [
                { type: 'value', name: '数量' },
                { type: 'value', name: '完工率(%)', min: 0, max: 100, splitLine: { show: false } }
            ],
            series: [
                { name: '订单数量', type: 'bar', barMaxWidth: 30, data: orderQty, itemStyle: { color: '#6ea8fe', borderRadius: [4, 4, 0, 0] } },
                { name: '完工合计', type: 'bar', barMaxWidth: 30, data: finishedQty, itemStyle: { color: '#198754', borderRadius: [4, 4, 0, 0] } },
                {
                    name: '平均完工率', type: 'line', yAxisIndex: 1, data: progress, symbolSize: 7, connectNulls: false,
                    lineStyle: { color: '#fd7e14', width: 2 }, itemStyle: { color: '#fd7e14' }
                }
            ]
        }, true);
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/statistics/order-summary/page', params(true), function (page) {
            var list = page.list || [];
            var html = '';
            if (list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无订单汇总数据</td></tr>';
            } else {
                $.each(list, function (i, r) {
                    var hasRate = r.avgProgress !== null && r.avgProgress !== undefined;
                    var rate = num(r.avgProgress);
                    var rateHtml = hasRate
                        ? '<div class="d-flex align-items-center gap-2"><div class="progress flex-grow-1" style="height:8px;"><div class="progress-bar ' + (rate >= 100 ? 'bg-success' : (rate >= 50 ? 'bg-primary' : 'bg-warning')) + '" style="width:' + Math.min(100, rate) + '%"></div></div><span class="small fw-semibold" style="width:52px;text-align:right;">' + rate.toFixed(2) + '%</span></div>'
                        : '<span class="text-muted small">未下工单</span>';
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.orderNo) + '</span></td>' +
                        '<td>' + esc(r.productName) + '</td>' +
                        '<td class="text-end">' + esc(r.orderQty) + '</td>' +
                        '<td class="small">' + esc(r.deliveryDate) + '</td>' +
                        '<td>' + dictBadge('order_status', r.orderStatus) + '</td>' +
                        '<td class="text-end">' + esc(r.woCount) + '</td>' +
                        '<td class="text-end">' + esc(r.activeWoCount) + '</td>' +
                        '<td class="text-end">' + esc(r.totalPlanQty) + '</td>' +
                        '<td class="text-end">' + esc(r.totalFinishedQty) + '</td>' +
                        '<td>' + rateHtml + '</td>' +
                        '</tr>';
                });
            }
            $('#order-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#order-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#order-pager'), page, loadList);
            renderChart(list);
        });
    }

    function reload() {
        loadSummary();
        loadList(1);
    }

    $(function () {
        AquaMES.loadDict('order_status', function () {
            AquaMES.fillDictSelect($('#q-orderStatus'), 'order_status', '', '全部');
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
