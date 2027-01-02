/* 风险预警中心页面脚本 */
(function ($) {
    'use strict';

    var allAlerts = [];
    var summary = {};
    var statusFilter = 'ALL';
    var typeFilter = '';

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function levelBadge(a) {
        var cls = a.level === 'HIGH' ? 'text-bg-danger' : (a.level === 'MEDIUM' ? 'text-bg-warning' : 'text-bg-info');
        return '<span class="badge ' + cls + '">' + esc(a.levelLabel) + '</span>';
    }

    function statusBadge(a) {
        if (a.status === 'ACK') {
            return '<span class="badge text-bg-success">已读</span>';
        }
        if (a.status === 'IGNORED') {
            return '<span class="badge text-bg-secondary">已忽略</span>';
        }
        return '<span class="badge text-bg-primary">未读</span>';
    }

    function typeBadge(a) {
        return '<span class="badge text-bg-light border">' + esc(a.typeLabel) + '</span>';
    }

    function renderSummary() {
        $('#sum-total').text(summary.total || 0);
        $('#sum-high').text(summary.high || 0);
        $('#sum-unread').text(summary.unread || 0);
        $('#sum-ack').text(summary.acknowledged || 0);
        $('#sum-ignored').text(summary.ignored || 0);
    }

    function actionButtons(a) {
        var buttons = '';
        if (a.actionUrl) {
            buttons += '<a href="' + esc(a.actionUrl) + '" class="btn btn-sm btn-primary">' +
                '<i class="bi bi-box-arrow-up-right me-1"></i>' + esc(a.actionLabel || '去处理') + '</a>';
        }
        if (a.status === 'NEW') {
            buttons += '<button type="button" class="btn btn-sm btn-outline-success" data-act="ack" data-key="' + esc(a.key) + '">' +
                '<i class="bi bi-check2 me-1"></i>标记已读</button>';
            buttons += '<button type="button" class="btn btn-sm btn-outline-secondary" data-act="ignore" data-key="' + esc(a.key) + '">' +
                '<i class="bi bi-eye-slash me-1"></i>忽略 24 小时</button>';
        } else if (a.status === 'ACK') {
            buttons += '<button type="button" class="btn btn-sm btn-outline-secondary" data-act="ignore" data-key="' + esc(a.key) + '">' +
                '<i class="bi bi-eye-slash me-1"></i>忽略 24 小时</button>';
            buttons += '<button type="button" class="btn btn-sm btn-outline-primary" data-act="restore" data-key="' + esc(a.key) + '">' +
                '<i class="bi bi-arrow-counterclockwise me-1"></i>恢复未读</button>';
        } else if (a.status === 'IGNORED') {
            buttons += '<button type="button" class="btn btn-sm btn-outline-primary" data-act="restore" data-key="' + esc(a.key) + '">' +
                '<i class="bi bi-arrow-counterclockwise me-1"></i>恢复预警</button>';
        }
        return buttons;
    }

    function renderList() {
        var rows = $.grep(allAlerts, function (a) {
            if (statusFilter !== 'ALL' && a.status !== statusFilter) {
                return false;
            }
            if (typeFilter && a.type !== typeFilter) {
                return false;
            }
            return true;
        });
        $('#alert-list-meta').text('当前显示 ' + rows.length + ' 条 / 可见预警共 ' + allAlerts.length + ' 条');

        var $box = $('#alert-list');
        if (rows.length === 0) {
            $box.html('<div class="aq-card"><div class="aq-card-body text-center text-muted py-5">' +
                '<i class="bi bi-check-circle fs-2 d-block mb-2 text-success opacity-75"></i>' +
                '<div>当前筛选条件下没有预警记录。</div>' +
                '<div class="small mt-1">可切换筛选条件，或点击右上角“刷新”重新扫描业务数据。</div>' +
                '</div></div>');
            return;
        }
        var html = '';
        $.each(rows, function (i, a) {
            var levelCls = a.level === 'HIGH' ? 'danger' : (a.level === 'MEDIUM' ? 'warning' : 'info');
            var ignoredCls = a.status === 'IGNORED' ? ' is-ignored' : '';
            html += '<div class="aq-card mb-3 aq-alert-card level-' + esc(a.level) + ignoredCls + '">' +
                '<div class="aq-card-body">' +
                '<div class="d-flex flex-wrap align-items-center gap-2 mb-2">' +
                levelBadge(a) + typeBadge(a) + statusBadge(a) +
                '<span class="ms-auto small text-muted"><i class="bi bi-clock me-1"></i>' + esc(a.timeText) + '</span>' +
                '</div>' +
                '<div class="aq-alert-title">' + esc(a.title) + '</div>' +
                '<div class="aq-alert-content mt-1">' + esc(a.content) + '</div>' +
                '<div class="aq-alert-suggestion mt-2"><i class="bi bi-lightbulb me-1"></i>处置建议：' + esc(a.suggestion) + '</div>' +
                (a.status === 'IGNORED' && a.ignoreUntil
                    ? '<div class="small text-muted mt-1"><i class="bi bi-eye-slash me-1"></i>已忽略至 ' + esc(AquaMES.formatDateTime(a.ignoreUntil)) + '，到期后自动恢复为未读。</div>'
                    : '') +
                '<div class="d-flex flex-wrap align-items-center gap-2 mt-3">' + actionButtons(a) + '</div>' +
                '</div>' +
                '<div class="aq-alert-stripe bg-' + levelCls + '"></div>' +
                '</div>';
        });
        $box.html(html);
    }

    function loadAlerts(showToast) {
        var $btn = $('#btn-alert-refresh');
        $btn.prop('disabled', true);
        $btn.find('i').addClass('aq-spin');
        AquaMES.get('/api/alert/list', {}, function (data) {
            data = data || {};
            allAlerts = data.alerts || [];
            summary = data.summary || {};
            renderSummary();
            renderList();
            if (showToast) {
                AquaMES.toast('预警数据已刷新', 'success');
            }
        }).always(function () {
            $btn.prop('disabled', false);
            $btn.find('i').removeClass('aq-spin');
        });
    }

    function doAction(act, key, $btn) {
        var labels = { ack: '标记已读', ignore: '忽略 24 小时', restore: '恢复预警' };
        $btn.prop('disabled', true);
        AquaMES.postJson('/api/alert/' + act, { key: key }, function () {
            AquaMES.toast('已' + labels[act], 'success');
            loadAlerts(false);
        }).always(function () {
            $btn.prop('disabled', false);
        });
    }

    $(function () {
        $('#btn-alert-refresh').on('click', function () { loadAlerts(true); });
        $('#alert-status-filter').on('click', 'button[data-status]', function () {
            $('#alert-status-filter button').removeClass('btn-primary').addClass('btn-outline-primary');
            $(this).removeClass('btn-outline-primary').addClass('btn-primary');
            statusFilter = $(this).attr('data-status');
            renderList();
        });
        $('#alert-type-filter').on('change', function () {
            typeFilter = $(this).val() || '';
            renderList();
        });
        $('#alert-list').on('click', 'button[data-act]', function () {
            doAction($(this).attr('data-act'), $(this).attr('data-key'), $(this));
        });
        loadAlerts(false);
    });
})(jQuery);
