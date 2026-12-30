/* 采集配置页面脚本 */
(function ($) {
    'use strict';

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function text(id, value) {
        $(id).text(value === null || value === undefined || value === '' ? '-' : value);
    }

    function renderConfig(data) {
        var enabled = !!data.enabled;
        $('#cfg-enabled').html('<span class="badge ' + (enabled ? 'text-bg-success' : 'text-bg-secondary') + '">'
            + (enabled ? '已启用（定时自动轮询）' : '未启用（仅手工触发）') + '</span>');
        text('#cfg-interval', (data.pollIntervalMs || 0) + ' ms');

        var rt = data.runtime || {};
        text('#cfg-lastTime', rt.lastPollTime ? AquaMES.formatDateTime(rt.lastPollTime) : '-');
        if (rt.lastSuccess === true) {
            $('#cfg-lastResult').html('<span class="text-success fw-semibold">成功</span>：成功 '
                + (rt.lastSuccessCount || 0) + ' 个 / 失败 ' + (rt.lastFailCount || 0) + ' 个');
        } else if (rt.lastSuccess === false) {
            $('#cfg-lastResult').html('<span class="text-danger fw-semibold">失败</span>：成功 '
                + (rt.lastSuccessCount || 0) + ' 个 / 失败 ' + (rt.lastFailCount || 0) + ' 个');
        } else {
            $('#cfg-lastResult').text('尚未轮询');
        }
        text('#cfg-pollCount', (rt.pollCount === null || rt.pollCount === undefined) ? 0 : rt.pollCount);
        text('#cfg-lastMessage', rt.lastMessage || '-');

        var serial = data.serial || {};
        text('#cfg-port', serial.port || '-');
        text('#cfg-baudRate', serial.baudRate || '-');
        text('#cfg-dataBits', serial.dataBits || '-');
        text('#cfg-stopBits', serial.stopBits || '-');
        text('#cfg-parity', serial.parity || '-');

        var stats = data.stats || {};
        text('#stat-totalCount', stats.totalCount || 0);
        text('#stat-todayCount', stats.todayCount || 0);
        text('#stat-normalCount', stats.normalCount || 0);
        text('#stat-parseFailCount', stats.parseFailCount || 0);
        text('#stat-voidCount', stats.voidCount || 0);

        var slaves = data.slaves || [];
        var html = '';
        if (slaves.length === 0) {
            html = '<tr><td colspan="7" class="aq-empty"><i class="bi bi-inbox me-1"></i>未配置 Modbus 从站，请检查 application-collect.yml</td></tr>';
        } else {
            $.each(slaves, function (i, s) {
                var stationHtml = s.stationCode
                    ? '<span class="aq-code">' + esc(s.stationCode) + '</span> <span class="small">' + esc(s.stationName) + '</span>'
                    : (s.stationId ? '未匹配（ID ' + esc(s.stationId) + '）' : '-');
                var equipmentHtml = s.equipmentCode
                    ? '<span class="aq-code">' + esc(s.equipmentCode) + '</span> <span class="small">' + esc(s.equipmentName) + '</span>'
                    : (s.equipmentId ? '未匹配（ID ' + esc(s.equipmentId) + '）' : '-');
                html += '<tr>' +
                    '<td><span class="badge text-bg-light border">' + esc(s.typeLabel) + '</span> <code class="small">' + esc(s.type) + '</code></td>' +
                    '<td>' + esc(s.slaveId) + '</td>' +
                    '<td>' + esc(s.registerAddr) + '</td>' +
                    '<td>' + esc(s.registerCount) + '</td>' +
                    '<td>' + stationHtml + '</td>' +
                    '<td>' + equipmentHtml + '</td>' +
                    '<td class="small text-muted">' + esc(s.parseRule) + '</td>' +
                    '</tr>';
            });
        }
        $('#slave-tbody').html(html);
    }

    function loadConfig() {
        AquaMES.get('/api/collection/config', {}, function (data) {
            renderConfig(data || {});
        });
    }

    function renderPollResult(r) {
        var detailCount = (r.details || []).length;
        $('#poll-summary').text('轮询时间 ' + AquaMES.formatDateTime(r.pollTime) + '：共 ' + (r.totalSlaves || detailCount)
            + ' 个从站，成功 ' + (r.successCount || 0) + ' 个，失败 ' + (r.failCount || 0) + ' 个。');
        var errors = [];
        $.each(r.details || [], function (i, d) {
            if (!d.success && d.message) {
                errors.push('从站 ' + (d.slaveId === null || d.slaveId === undefined ? '-' : d.slaveId) + '：' + d.message);
            }
        });
        if (errors.length > 0) {
            $('#poll-errors').text('失败原因：' + errors.join('；')).removeClass('d-none');
        } else {
            $('#poll-errors').text('').addClass('d-none');
        }
        var html = '';
        $.each(r.details || [], function (i, d) {
            var parsed = (d.parsedValue === null || d.parsedValue === undefined || d.parsedValue === '')
                ? '-' : esc(d.parsedValue) + (d.parsedUnit ? ' ' + esc(d.parsedUnit) : '');
            var resultBadge = d.success
                ? '<span class="badge text-bg-success">采集成功</span>'
                : '<span class="badge text-bg-danger">采集失败</span>';
            html += '<tr>' +
                '<td><span class="badge text-bg-light border">' + esc(d.typeLabel) + '</span> <code class="small">' + esc(d.type) + '</code></td>' +
                '<td>' + esc(d.slaveId) + '</td>' +
                '<td>' + (d.rawValue ? '<code>' + esc(d.rawValue) + '</code>' : '-') + '</td>' +
                '<td>' + parsed + '</td>' +
                '<td>' + esc(d.recordId) + '</td>' +
                '<td>' + resultBadge + '</td>' +
                '<td class="small text-muted">' + esc(d.message) + '</td>' +
                '</tr>';
        });
        if (!html) {
            html = '<tr><td colspan="7" class="aq-empty">无轮询明细</td></tr>';
        }
        $('#poll-tbody').html(html);
        $('#poll-result-card').removeClass('d-none');
    }

    function pollOnce() {
        var $btn = $('#btn-poll-once');
        $btn.prop('disabled', true);
        var oldHtml = $btn.html();
        $btn.html('<span class="spinner-border spinner-border-sm me-1"></span>轮询中...');
        AquaMES.postJson('/api/collection/config/poll-once', {}, function (r) {
            renderPollResult(r || {});
            if ((r && r.successCount) > 0) {
                AquaMES.toast('轮询完成：成功 ' + r.successCount + ' 个，失败 ' + r.failCount + ' 个', 'success');
            } else {
                AquaMES.toast('轮询完成：成功 0 个，失败 ' + ((r && r.failCount) || 0) + ' 个，请查看下方原因', 'warning');
            }
            loadConfig();
        }).always(function () {
            $btn.prop('disabled', false).html(oldHtml);
        });
    }

    $(function () {
        loadConfig();
        $('#btn-refresh').on('click', loadConfig);
        $('#btn-poll-once').on('click', pollOnce);
    });
})(jQuery);
