/* 角色化生产指挥台（首页）脚本 */
(function ($) {
    'use strict';

    var charts = {};

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function toneColor(tone) {
        if (tone === 'danger') { return '#dc3545'; }
        if (tone === 'warning') { return '#f59e0b'; }
        if (tone === 'success') { return '#16a34a'; }
        if (tone === 'info') { return '#0dcaf0'; }
        if (tone === 'dark') { return '#475569'; }
        return '#0d6efd';
    }

    function setLoading(loading) {
        var $btn = $('#btn-dash-refresh');
        $btn.prop('disabled', loading);
        $btn.find('i').toggleClass('aq-spin', loading);
    }

    function renderKpis(kpis) {
        var $wrap = $('#dash-kpis');
        if (!kpis || kpis.length === 0) {
            $wrap.html('<div class="col-12"><div class="aq-card"><div class="aq-card-body text-center text-muted py-4">当前角色暂无可用指标，请从左侧菜单进入业务模块。</div></div></div>');
            return;
        }
        var gridCls = 'col-6 col-md-4 col-xl-2';
        if (kpis.length <= 3) {
            gridCls = 'col-12 col-sm-6 col-lg-4';
        } else if (kpis.length === 4) {
            gridCls = 'col-6 col-lg-3';
        }
        var html = '';
        $.each(kpis, function (i, k) {
            var inner = '<div class="d-flex justify-content-between align-items-start gap-2">' +
                '<div class="aq-kpi-label">' + esc(k.label) + '</div>' +
                '<span class="aq-dash-kpi-icon"><i class="bi ' + esc(k.icon || 'bi-graph-up') + '"></i></span>' +
                '</div>' +
                '<div class="aq-kpi-value">' + esc(k.value) + '<span class="aq-dash-unit">' + esc(k.unit || '') + '</span></div>' +
                '<div class="aq-kpi-sub">' + esc(k.sub) + '</div>';
            var cls = 'aq-kpi-card aq-dash-kpi tone-' + esc(k.tone || 'primary') + ' d-block h-100 text-decoration-none text-reset';
            if (k.url) {
                html += '<div class="' + gridCls + '"><a class="' + cls + '" href="' + esc(k.url) + '">' + inner + '</a></div>';
            } else {
                html += '<div class="' + gridCls + '"><div class="' + cls + '">' + inner + '</div></div>';
            }
        });
        $wrap.html(html);
    }

    function renderAlerts(summary, alerts) {
        summary = summary || {};
        var unread = summary.unread || 0;
        var $badge = $('#dash-alert-badge');
        $badge.text(unread > 0 ? unread + ' 条未读' : '0 未读');
        $badge.toggleClass('d-none', false);
        $badge.toggleClass('text-bg-danger', unread > 0);
        $badge.toggleClass('text-bg-success', unread === 0);

        var subParts = ['未解除 ' + (summary.total || 0) + ' 条', '高优先级 ' + (summary.high || 0) + ' 条'];
        if ((summary.ignored || 0) > 0) {
            subParts.push('已忽略 ' + summary.ignored + ' 条');
        }
        $('#dash-alert-sub').text(subParts.join(' · '));

        var $box = $('#dash-alerts');
        if (!alerts || alerts.length === 0) {
            $box.html('<div class="text-center text-muted py-4">' +
                '<i class="bi bi-check-circle fs-2 d-block mb-2 text-success opacity-75"></i>' +
                '<div>当前没有需要处理的预警，业务运行正常。</div>' +
                '<div class="small mt-1">系统会持续扫描库存、工单、质量、设备与账号安全规则。</div>' +
                '</div>');
            return;
        }
        var html = '';
        $.each(alerts, function (i, a) {
            var levelCls = a.level === 'HIGH' ? 'danger' : (a.level === 'MEDIUM' ? 'warning' : 'info');
            html += '<div class="aq-alert-mini level-' + esc(a.level) + '">' +
                '<div class="aq-alert-mini-body">' +
                '<div class="d-flex flex-wrap align-items-center gap-2">' +
                '<span class="badge text-bg-' + levelCls + '">' + esc(a.levelLabel) + '</span>' +
                '<span class="badge text-bg-light border">' + esc(a.typeLabel) + '</span>' +
                '<span class="fw-semibold">' + esc(a.title) + '</span>' +
                (a.status === 'ACK' ? '<span class="badge text-bg-secondary">已读</span>' : '') +
                '<span class="ms-auto small text-muted">' + esc(a.timeText) + '</span>' +
                '</div>' +
                '<div class="small text-muted mt-1">' + esc(a.content) + '</div>' +
                (a.actionUrl ? '<div class="mt-1"><a href="' + esc(a.actionUrl) + '" class="small fw-semibold text-decoration-none">' +
                    esc(a.actionLabel || '去处理') + ' <i class="bi bi-chevron-right"></i></a></div>' : '') +
                '</div></div>';
        });
        $box.html(html);
    }

    function renderActions(actions) {
        var $box = $('#dash-actions');
        if (!actions || actions.length === 0) {
            $box.html('<div class="small text-muted text-center py-3">暂无可用快捷入口</div>');
            return;
        }
        var html = '';
        $.each(actions, function (i, a) {
            html += '<a class="aq-quick-item" href="' + esc(a.url) + '">' +
                '<span class="aq-quick-icon text-' + esc(a.tone || 'primary') + '"><i class="bi ' + esc(a.icon || 'bi-grid') + '"></i></span>' +
                '<span class="min-w-0"><span class="d-block fw-semibold small">' + esc(a.label) + '</span>' +
                '<span class="d-block text-muted aq-quick-desc">' + esc(a.desc) + '</span></span></a>';
        });
        $box.html(html);
    }

    function renderLogs(logs) {
        var $card = $('#dash-logs-card');
        if (!logs || logs.length === 0) {
            $card.addClass('d-none');
            return;
        }
        var html = '';
        $.each(logs, function (i, l) {
            var ok = l.status === 0;
            html += '<tr>' +
                '<td class="small text-nowrap">' + esc(AquaMES.formatDateTime(l.operTime)) + '</td>' +
                '<td>' + esc(l.title) + '</td>' +
                '<td>' + esc(l.operName) + '</td>' +
                '<td class="small"><span class="aq-code">' + esc(l.operUrl) + '</span></td>' +
                '<td>' + (ok ? '<span class="badge text-bg-success">成功</span>' : '<span class="badge text-bg-danger" title="' + esc(l.errorMsg) + '">失败</span>') + '</td>' +
                '<td class="text-end">' + esc(l.costTime === null || l.costTime === undefined ? '-' : l.costTime) + '</td>' +
                '</tr>';
        });
        $('#dash-logs').html(html);
        $card.removeClass('d-none');
    }

    function disposeChart(id) {
        if (charts[id]) {
            charts[id].dispose();
            delete charts[id];
        }
    }

    function initChart(id) {
        var el = document.getElementById(id);
        if (!el) { return null; }
        disposeChart(id);
        charts[id] = echarts.init(el);
        return charts[id];
    }

    function setColHidden($wrap, hidden, colCls) {
        $wrap.toggleClass('d-none', hidden);
        if (!hidden) {
            $wrap.removeClass('col-lg-4 col-lg-5 col-lg-6 col-lg-7 col-lg-8 col-lg-12')
                .addClass(colCls);
        }
    }

    function renderCharts(data) {
        var trend = data.reportTrend || [];
        var woDist = data.woStatusDist || [];
        var defectDist = data.defectTypeDist || [];
        var hasTrend = trend.length > 0;
        var hasWo = woDist.length > 0;
        var hasDefect = defectDist.length > 0;
        var any = hasTrend || hasWo || hasDefect;
        $('#dash-charts').toggleClass('d-none', !any);
        if (!any) { return; }

        var trendCls = 'col-lg-7';
        var woCls = 'col-lg-5';
        var defectCls = 'col-lg-12';
        if (hasTrend && !hasWo && !hasDefect) {
            trendCls = 'col-lg-12';
        } else if (hasTrend && (hasWo ^ hasDefect)) {
            trendCls = 'col-lg-8';
            woCls = 'col-lg-4';
            defectCls = 'col-lg-4';
        } else if (!hasTrend && hasWo && hasDefect) {
            woCls = 'col-lg-6';
            defectCls = 'col-lg-6';
        }
        setColHidden($('#dash-trend-wrap'), !hasTrend, trendCls);
        setColHidden($('#dash-wo-wrap'), !hasWo, woCls);
        setColHidden($('#dash-defect-wrap'), !hasDefect, defectCls);

        if (hasTrend) {
            var c1 = initChart('dash-trend-chart');
            if (c1) {
                var dates = $.map(trend, function (p) {
                    var d = String(p.date || '');
                    return d.length >= 10 ? d.substring(5, 10) : d;
                });
                var good = $.map(trend, function (p) { return Number(p.goodPieces || 0); });
                var defect = $.map(trend, function (p) { return Number(p.defectPieces || 0); });
                var rates = $.map(trend, function (p) { return Number(p.yieldRate || 0); });
                c1.setOption({
                    color: ['#22c55e', '#ef4444', '#0d6efd'],
                    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
                    legend: { top: 0, right: 0, itemWidth: 12, itemHeight: 8, textStyle: { fontSize: 11 } },
                    grid: { left: 44, right: 48, top: 36, bottom: 26 },
                    xAxis: { type: 'category', data: dates, axisTick: { alignWithLabel: true }, axisLabel: { fontSize: 11 } },
                    yAxis: [
                        { type: 'value', name: '片数', nameTextStyle: { fontSize: 11 }, axisLabel: { fontSize: 11 } },
                        { type: 'value', name: '成品率(%)', min: 0, max: 100, nameTextStyle: { fontSize: 11 }, axisLabel: { fontSize: 11, formatter: '{value}%' }, splitLine: { show: false } }
                    ],
                    series: [
                        { name: '成品片数', type: 'bar', stack: 'pieces', barMaxWidth: 26, data: good },
                        { name: '残次片数', type: 'bar', stack: 'pieces', barMaxWidth: 26, data: defect },
                        {
                            name: '成品率', type: 'line', yAxisIndex: 1, smooth: true, symbolSize: 6,
                            data: rates, label: { show: true, formatter: '{c}%', fontSize: 10, position: 'top' },
                            lineStyle: { width: 2 }
                        }
                    ]
                });
            }
        }

        if (hasWo) {
            var c2 = initChart('dash-wo-chart');
            if (c2) {
                c2.setOption({
                    color: ['#94a3b8', '#38bdf8', '#0d6efd', '#22c55e', '#475569'],
                    tooltip: { trigger: 'item', formatter: '{b}：{c} 单（{d}%）' },
                    legend: { bottom: 0, itemWidth: 10, itemHeight: 8, textStyle: { fontSize: 11 } },
                    series: [{
                        type: 'pie', radius: ['46%', '70%'], center: ['50%', '44%'],
                        avoidLabelOverlap: true,
                        itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
                        label: { show: true, formatter: '{b}\n{c} 单', fontSize: 11 },
                        data: $.map(woDist, function (d) { return { name: d.name, value: Number(d.value || 0) }; })
                    }]
                });
            }
        }

        if (hasDefect) {
            var c3 = initChart('dash-defect-chart');
            if (c3) {
                var names = $.map(defectDist, function (d) { return d.name; }).reverse();
                var vals = $.map(defectDist, function (d) { return Number(d.value || 0); }).reverse();
                c3.setOption({
                    color: ['#f59e0b'],
                    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
                    grid: { left: 90, right: 44, top: 10, bottom: 24 },
                    xAxis: { type: 'value', axisLabel: { fontSize: 11 } },
                    yAxis: { type: 'category', data: names, axisLabel: { fontSize: 11 } },
                    series: [{
                        type: 'bar', barMaxWidth: 22, data: vals,
                        itemStyle: { borderRadius: [0, 4, 4, 0] },
                        label: { show: true, position: 'right', fontSize: 11 }
                    }]
                });
            }
        }
    }

    function render(data) {
        data = data || {};
        $('#dash-generated-at').text('更新于 ' + AquaMES.formatDateTime(data.generatedAt));
        renderKpis(data.kpis);
        renderAlerts(data.alertSummary, data.alerts);
        renderActions(data.quickActions);
        renderLogs(data.recentLogs);
        renderCharts(data);
    }

    function loadDashboard(showToast) {
        setLoading(true);
        AquaMES.get('/api/dashboard/overview', {}, function (data) {
            render(data);
            if (showToast) {
                AquaMES.toast('工作台数据已刷新', 'success');
            }
        }).always(function () {
            setLoading(false);
        });
    }

    $(function () {
        $('#btn-dash-refresh').on('click', function () { loadDashboard(true); });
        loadDashboard(false);
        $(window).on('resize', function () {
            $.each(charts, function (id, chart) {
                if (chart && !chart.isDisposed()) {
                    chart.resize();
                }
            });
        });
    });
})(jQuery);
