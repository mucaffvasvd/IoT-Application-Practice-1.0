/* 故障诊断辅助页面脚本 */
(function ($) {
    'use strict';

    var state = { result: null, currentEmployee: null, employeeLoaded: false, reported: false };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function listHtml(items, ordered) {
        if (!items || !items.length) {
            return '<div class="text-muted small">暂无</div>';
        }
        var tag = ordered ? 'ol' : 'ul';
        var html = '<' + tag + ' class="mb-0 small ps-3">';
        $.each(items, function (i, item) {
            html += '<li class="mb-1">' + esc(item) + '</li>';
        });
        return html + '</' + tag + '>';
    }

    function riskBadge(level) {
        var cls = level === '高' ? 'text-bg-danger' : (level === '中' ? 'text-bg-warning' : 'text-bg-info');
        return '<span class="badge ' + cls + '">风险等级：' + esc(level) + '</span>';
    }

    function statusLabel(s) {
        return ['待派工', '已派工', '维修中', '已完工', '已关闭'][s] || ('状态' + s);
    }

    function severityLabel(s) {
        return ['一般', '重要', '紧急'][s - 1] || ('级别' + s);
    }

    function renderResult(vo) {
        state.result = vo;
        state.reported = false;
        var casesHtml = '';
        if (!vo.similarCases || vo.similarCases.length === 0) {
            casesHtml = '<div class="text-muted small">该设备暂无历史故障记录</div>';
        } else {
            casesHtml = '<div class="table-responsive"><table class="table table-sm aq-table mb-0"><thead><tr>' +
                '<th>故障单号</th><th>故障描述</th><th>紧急程度</th><th>状态</th><th>上报时间</th></tr></thead><tbody>';
            $.each(vo.similarCases, function (i, c) {
                casesHtml += '<tr>' +
                    '<td><span class="aq-code">' + esc(c.faultNo) + '</span></td>' +
                    '<td class="small">' + esc(c.faultDesc) + '</td>' +
                    '<td class="small">' + severityLabel(c.severity) + '</td>' +
                    '<td class="small">' + statusLabel(c.status) + '</td>' +
                    '<td class="small text-muted">' + AquaMES.formatDateTime(c.reportTime) + '</td>' +
                    '</tr>';
            });
            casesHtml += '</tbody></table></div>';
        }

        var partsHtml = '';
        $.each(vo.suggestedParts || [], function (i, p) {
            partsHtml += '<span class="badge text-bg-light border me-1 mb-1">' + esc(p) + '</span>';
        });
        if (!partsHtml) { partsHtml = '<span class="text-muted small">暂无建议</span>'; }

        var html = '' +
            '<div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-2">' +
            '  <div><div class="fw-semibold">' + esc(vo.equipmentCode) + ' ' + esc(vo.equipmentName) + '</div>' +
            '  <div class="small text-muted">设备类型：' + esc(vo.equipmentType) + '　诊断时间：' + AquaMES.formatDateTime(vo.diagnosisTime) + '</div></div>' +
            '  <div>' + riskBadge(vo.riskLevel) + '</div>' +
            '</div>' +
            '<div class="alert alert-light border small">' + esc(vo.summary) + '<br><span class="text-muted">命中规则：' + esc(vo.matchedRule) + '</span></div>' +
            (vo.safetyTips && vo.safetyTips.length ? '<div class="alert alert-warning small py-2"><div class="fw-semibold mb-1"><i class="bi bi-exclamation-triangle me-1"></i>安全提示</div>' + listHtml(vo.safetyTips, false) + '</div>' : '') +
            '<div class="fw-semibold small mb-2"><i class="bi bi-search me-1 text-primary"></i>可能原因（按可能性排序）</div>' +
            '<div class="mb-3">' + listHtml(vo.possibleCauses, true) + '</div>' +
            '<div class="fw-semibold small mb-2"><i class="bi bi-list-check me-1 text-primary"></i>建议排查步骤</div>' +
            '<div class="mb-3">' + listHtml(vo.checkSteps, true) + '</div>' +
            '<div class="fw-semibold small mb-2"><i class="bi bi-box-seam me-1 text-primary"></i>可能需要更换的备件</div>' +
            '<div class="mb-3">' + partsHtml + '</div>' +
            '<div class="fw-semibold small mb-2"><i class="bi bi-clock-history me-1 text-primary"></i>同设备历史故障（最近 ' + ((vo.similarCases || []).length) + ' 条）</div>' +
            casesHtml;
        $('#diag-result').html(html);
        updateReportButton();
    }

    function updateReportButton() {
        var $btn = $('#btn-report-fault');
        if (!$btn.length) { return; }
        if (!state.result || !state.employeeLoaded || !state.currentEmployee) {
            $btn.addClass('d-none');
            if (state.result && state.employeeLoaded && !state.currentEmployee) {
                $('#diag-report-tip').text('当前账号未绑定在职员工，无法直接上报故障单，请前往“故障上报”页面手工上报。');
            }
            return;
        }
        $btn.removeClass('d-none').prop('disabled', state.reported);
        $('#diag-report-tip').text(state.reported ? '已按本次诊断结果生成故障单。' : '');
    }

    function loadEquipments() {
        AquaMES.get('/api/equipment/equipment/options', {}, function (list) {
            var html = '<option value="">请选择设备</option>';
            $.each(list || [], function (i, e) {
                html += '<option value="' + e.equipmentId + '">' + esc(e.equipmentCode + ' - ' + e.equipmentName + '（' + e.equipmentType + '）') + '</option>';
            });
            $('#diag-equipmentId').html(html);
        });
    }

    function loadCurrentEmployee() {
        AquaMES.get('/api/equipment/options/currentEmployee', {}, function (emp) {
            state.currentEmployee = emp || null;
            state.employeeLoaded = true;
            updateReportButton();
        });
    }

    function analyze() {
        var equipmentId = $('#diag-equipmentId').val();
        var desc = $('#diag-desc').val().trim();
        var severity = parseInt($('#diag-severity').val(), 10);
        if (!equipmentId) { AquaMES.toast('请选择故障设备', 'warning'); return; }
        if (!desc) { AquaMES.toast('请填写故障现象描述', 'warning'); return; }
        if (desc.length > 500) { AquaMES.toast('故障描述不能超过 500 个字符', 'warning'); return; }
        AquaMES.postJson('/api/equipment/diagnosis/analyze', {
            equipmentId: Number(equipmentId),
            faultDesc: desc,
            severity: severity
        }, function (vo) {
            renderResult(vo);
            if (window.AQ_PERMS && window.AQ_PERMS.reportFault) {
                $('#btn-report-fault').removeClass('d-none');
            }
        });
    }

    function reportFault() {
        if (!state.result) { return; }
        if (state.reported) { AquaMES.toast('本次诊断结果已上报故障单，请勿重复提交', 'warning'); return; }
        AquaMES.postJson('/api/equipment/fault/add', {
            equipmentId: state.result.equipmentId,
            faultDesc: $('#diag-desc').val().trim(),
            severity: parseInt($('#diag-severity').val(), 10),
            reporterId: state.currentEmployee ? state.currentEmployee.empId : null,
            remark: '由故障诊断辅助生成（命中规则：' + state.result.matchedRule + '）'
        }, function () {
            state.reported = true;
            updateReportButton();
            AquaMES.toast('故障单上报成功，可在“故障上报”页面查看派工进度', 'success');
        });
    }

    $(function () {
        loadEquipments();
        loadCurrentEmployee();
        $('#diag-desc').on('input', function () {
            $('#diag-desc-count').text($(this).val().length);
        });
        $('#btn-analyze').on('click', analyze);
        $('#btn-report-fault').on('click', reportFault);
    });
})(jQuery);
