/* 设备维修派工页面脚本 */
(function ($) {
    'use strict';

    var state = {
        pageNum: 1,
        pageSize: 10,
        rows: {},
        pendingMap: {},
        repairers: [],
        repairersLoaded: false,
        dispatchMode: 'dispatch'
    };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function dictBadge(dictType, value) {
        var label = AquaMES.dictLabel(dictType, value);
        if (!label) { label = value === null || value === undefined ? '-' : String(value); }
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

    function loadRepairers(cb) {
        if (state.repairersLoaded) {
            if (cb) { cb(); }
            return;
        }
        AquaMES.get('/api/equipment/options/repairers', {}, function (list) {
            state.repairers = list || [];
            state.repairersLoaded = true;
            fillRepairerSearch();
            if (cb) { cb(); }
        });
    }

    function fillRepairerSearch() {
        var html = '<option value="">全部</option>';
        $.each(state.repairers, function (i, e) {
            html += '<option value="' + e.empId + '">'
                + AquaMES.escapeHtml(e.empNo + ' - ' + e.empName) + '</option>';
        });
        $('#q-repairerId').html(html);
    }

    function fillRepairerSelect($sel, selectedId, placeholder) {
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        var html = '<option value="">' + AquaMES.escapeHtml(placeholder) + '</option>';
        $.each(state.repairers, function (i, e) {
            html += '<option value="' + e.empId + '"' + (String(e.empId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(e.empNo + ' - ' + e.empName + (e.post ? '（' + e.post + '）' : '')) + '</option>';
        });
        $sel.html(html);
    }

    function loadPendingFaults() {
        if ($('#pending-card').length === 0) { return; }
        AquaMES.get('/api/equipment/options/pendingFaults', {}, function (list) {
            list = list || [];
            state.pendingMap = {};
            var html = '';
            if (list.length === 0) {
                html = '<tr><td colspan="7" class="aq-empty"><i class="bi bi-check2-circle me-1"></i>暂无待派工故障</td></tr>';
            } else {
                $.each(list, function (i, f) {
                    state.pendingMap[f.faultId] = f;
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(f.faultNo) + '</span></td>' +
                        '<td><span class="aq-code">' + esc(f.equipmentCode) + '</span> <span class="small">' + esc(f.equipmentName) + '</span></td>' +
                        '<td class="small">' + esc(f.faultDesc) + '</td>' +
                        '<td>' + dictBadge('severity', f.severity) + '</td>' +
                        '<td>' + esc(f.reporterName) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(f.reportTime) + '</td>' +
                        '<td class="text-end aq-actions"><button class="btn btn-outline-primary btn-sm" data-act="dispatch-pending" data-id="' + f.faultId + '">派工</button></td>' +
                        '</tr>';
                });
            }
            $('#pending-tbody').html(html);
            $('#pending-count').text(list.length);
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            repairNo: $('#q-repairNo').val().trim(),
            faultNo: $('#q-faultNo').val().trim(),
            equipmentKeyword: $('#q-equipmentKeyword').val().trim(),
            repairerId: $('#q-repairerId').val(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/equipment/repair/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无派工维修单</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.repairId] = r;
                    var ops = '';
                    if (r.status === 0 && window.AQ_PERMS.dispatch) {
                        ops += '<button class="btn btn-outline-warning btn-sm me-1" data-act="reassign" data-id="' + r.repairId + '">改派</button>';
                    }
                    if (r.status === 0 && window.AQ_PERMS.start) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="start" data-id="' + r.repairId + '">开工</button>';
                    }
                    if (r.status === 1 && window.AQ_PERMS.finish) {
                        ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="finish" data-id="' + r.repairId + '">完工</button>';
                    }
                    if (r.status === 2 && window.AQ_PERMS.finish) {
                        ops += '<button class="btn btn-outline-secondary btn-sm me-1" data-act="close" data-id="' + r.repairId + '">关闭归档</button>';
                    }
                    ops += '<button class="btn btn-outline-secondary btn-sm" data-act="detail" data-id="' + r.repairId + '">详情</button>';
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.repairNo) + '</span></td>' +
                        '<td><span class="aq-code">' + esc(r.faultNo) + '</span></td>' +
                        '<td><span class="aq-code">' + esc(r.equipmentCode) + '</span> <span class="small">' + esc(r.equipmentName) + '</span></td>' +
                        '<td>' + esc(r.repairerName) + ' <span class="text-muted small">' + esc(r.repairerNo || '') + '</span></td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.dispatchTime) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.startTime) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.finishTime) + '</td>' +
                        '<td>' + esc(r.repairResult) + '</td>' +
                        '<td>' + dictBadge('repair_status', r.status) + '</td>' +
                        '<td class="text-end aq-actions">' + ops + '</td>' +
                        '</tr>';
                });
            }
            $('#repair-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#repair-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#repair-pager'), page, loadList);
        });
    }

    function openDispatchFromPending(faultId) {
        var f = state.pendingMap[faultId];
        if (!f) { return; }
        state.dispatchMode = 'dispatch';
        $('#dispatch-form')[0].reset();
        $('#dispatch-mode').val('dispatch');
        $('#dispatch-faultId').val(f.faultId);
        $('#dispatch-modal-title').text('故障派工');
        $('#dispatch-info').html(
            '故障单：<span class="aq-code">' + esc(f.faultNo) + '</span>　设备：' + esc(f.equipmentCode + ' ' + f.equipmentName) + '<br>' +
            '故障描述：' + esc(f.faultDesc) + '　紧急程度：' + dictBadge('severity', f.severity)
        );
        $('#dispatch-reason-wrap').addClass('d-none');
        $('#dispatch-reason').val('');
        $('#dispatch-repairer-hint').text('仅可选在职且已绑定启用账号的员工，设备维修员优先。派工后设备状态置为“维修中”。');
        $('#dispatch-submit-text').text('确认派工');
        fillRepairerSelect($('#dispatch-repairerId'), null, '请选择维修人');
        AquaMES.showModal('dispatch-modal');
    }

    function openReassign(repairId) {
        var r = state.rows[repairId];
        if (!r) { return; }
        if (r.status !== 0) { AquaMES.toast('仅未开工的派工单可以改派', 'warning'); return; }
        state.dispatchMode = 'reassign';
        $('#dispatch-form')[0].reset();
        $('#dispatch-mode').val('reassign');
        $('#dispatch-faultId').val(r.faultId);
        $('#dispatch-modal-title').text('改派维修人');
        $('#dispatch-info').html(
            '维修单：<span class="aq-code">' + esc(r.repairNo) + '</span>　故障单：<span class="aq-code">' + esc(r.faultNo) + '</span><br>' +
            '设备：' + esc(r.equipmentCode + ' ' + r.equipmentName) + '　原维修人：' + esc(r.repairerName) + '<br>' +
            '故障描述：' + esc(r.faultDesc)
        );
        $('#dispatch-reason-wrap').removeClass('d-none');
        $('#dispatch-reason').val('');
        $('#dispatch-repairer-hint').text('请选择新的维修人（在职且已绑定启用账号）；新维修人不能与原维修人相同。');
        $('#dispatch-submit-text').text('确认改派');
        fillRepairerSelect($('#dispatch-repairerId'), null, '请选择新维修人');
        AquaMES.showModal('dispatch-modal');
    }

    function saveDispatch() {
        var mode = $('#dispatch-mode').val();
        var faultId = $('#dispatch-faultId').val();
        var repairerId = $('#dispatch-repairerId').val();
        var reason = $('#dispatch-reason').val().trim();
        if (!faultId) { return; }
        if (!repairerId) { AquaMES.toast('请选择维修人', 'warning'); return; }
        if (mode === 'reassign' && !reason) { AquaMES.toast('请填写改派原因', 'warning'); return; }
        AquaMES.postJson('/api/equipment/repair/dispatch', {
            faultId: Number(faultId),
            repairerId: Number(repairerId),
            reassignReason: mode === 'reassign' ? reason : null
        }, function () {
            AquaMES.hideModal('dispatch-modal');
            AquaMES.toast(mode === 'reassign' ? '改派成功，已生成新派工单' : '派工成功，等待维修员开工', 'success');
            loadList();
            loadPendingFaults();
        });
    }

    function startRepair(repairId) {
        var r = state.rows[repairId];
        if (!r) { return; }
        AquaMES.confirmAction('确认维修单 ' + r.repairNo + ' 开工吗？开工后故障单与派工单进入“维修中”。', function () {
            AquaMES.postJson('/api/equipment/repair/start', { repairId: repairId }, function () {
                AquaMES.toast('维修开工成功', 'success');
                loadList();
                loadPendingFaults();
            });
        });
    }

    var sparePartsLoaded = false;

    function loadSpareParts(cb) {
        if (sparePartsLoaded) {
            if (cb) { cb(); }
            return;
        }
        AquaMES.get('/api/equipment/spare-part/options', {}, function (list) {
            var html = '';
            $.each(list || [], function (i, p) {
                var label = p.materialName + (p.spec ? '（' + p.spec + '）' : '') + ' - ' + p.materialCode;
                html += '<option value="' + AquaMES.escapeHtml(label) + '"></option>';
            });
            $('#spare-parts-list').html(html);
            sparePartsLoaded = true;
            if (cb) { cb(); }
        });
    }

    function openFinish(repairId) {
        var r = state.rows[repairId];
        if (!r) { return; }
        $('#finish-form')[0].reset();
        $('#finish-repairId').val(r.repairId);
        $('#finish-info').html(
            '维修单：<span class="aq-code">' + esc(r.repairNo) + '</span>　故障单：<span class="aq-code">' + esc(r.faultNo) + '</span><br>' +
            '设备：' + esc(r.equipmentCode + ' ' + r.equipmentName) + '　维修人：' + esc(r.repairerName) + '<br>' +
            '故障描述：' + esc(r.faultDesc)
        );
        $('#finish-repairResult').val('已修复');
        $('#finish-remark').val(r.remark || '');
        loadSpareParts();
        AquaMES.showModal('finish-modal');
    }

    function saveFinish() {
        var repairId = $('#finish-repairId').val();
        var measure = $('#finish-repairMeasure').val().trim();
        var result = $('#finish-repairResult').val().trim();
        var hoursText = $('#finish-workHours').val();
        if (!repairId) { return; }
        if (!measure) { AquaMES.toast('维修报告未填写维修措施时不能完工', 'warning'); return; }
        if (!result) { AquaMES.toast('维修报告未填写处理结果时不能完工', 'warning'); return; }
        if (hoursText !== '' && Number(hoursText) < 0) { AquaMES.toast('维修工时不能为负数', 'warning'); return; }
        var dto = {
            repairId: Number(repairId),
            repairMeasure: measure,
            replacedParts: $('#finish-replacedParts').val().trim(),
            workHours: hoursText === '' ? null : Number(hoursText),
            repairResult: result,
            remark: $('#finish-remark').val().trim()
        };
        AquaMES.postJson('/api/equipment/repair/finish', dto, function () {
            AquaMES.hideModal('finish-modal');
            AquaMES.toast('维修完工提交成功，设备已恢复正常', 'success');
            loadList();
            loadPendingFaults();
        });
    }

    function closeFault(repairId) {
        var r = state.rows[repairId];
        if (!r) { return; }
        AquaMES.confirmAction('确认关闭故障单 ' + r.faultNo + ' 及维修单 ' + r.repairNo + ' 吗？关闭后归档，仅可查询。', function () {
            AquaMES.postJson('/api/equipment/repair/close', { faultId: r.faultId }, function () {
                AquaMES.toast('故障单与派工单已关闭归档', 'success');
                loadList();
                loadPendingFaults();
            });
        });
    }

    function openDetail(repairId) {
        AquaMES.get('/api/equipment/repair/' + repairId, {}, function (r) {
            var rows = [
                ['维修单号', '<span class="aq-code">' + esc(r.repairNo) + '</span>'],
                ['派工单状态', dictBadge('repair_status', r.status)],
                ['故障单号', '<span class="aq-code">' + esc(r.faultNo) + '</span> ' + dictBadge('fault_status', r.faultStatus)],
                ['故障设备', esc(r.equipmentCode) + ' ' + esc(r.equipmentName)],
                ['故障描述', esc(r.faultDesc)],
                ['紧急程度', dictBadge('severity', r.faultSeverity)],
                ['上报人 / 上报时间', esc(r.reporterName) + ' / ' + AquaMES.formatDateTime(r.reportTime)],
                ['维修人', esc(r.repairerName) + (r.repairerNo ? ' <span class="text-muted small">' + esc(r.repairerNo) + '</span>' : '')],
                ['派工人 / 派工时间', esc(r.dispatchByName) + ' / ' + AquaMES.formatDateTime(r.dispatchTime)],
                ['开工时间', AquaMES.formatDateTime(r.startTime)],
                ['完工时间', AquaMES.formatDateTime(r.finishTime)],
                ['维修措施', esc(r.repairMeasure)],
                ['更换备件', esc(r.replacedParts)],
                ['维修工时（小时）', esc(r.workHours)],
                ['维修结果', esc(r.repairResult)],
                ['备注', esc(r.remark)]
            ];
            var html = '<table class="table table-sm mb-0"><tbody>';
            $.each(rows, function (i, row) {
                html += '<tr><th class="text-muted" style="width:150px;">' + row[0] + '</th><td>' + row[1] + '</td></tr>';
            });
            html += '</tbody></table>';
            $('#detail-body').html(html);
            AquaMES.showModal('detail-modal');
        });
    }

    $(function () {
        AquaMES.loadDict('repair_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'repair_status', '', '全部');
            loadRepairers(function () {
                loadList(1);
                loadPendingFaults();
            });
        });
        AquaMES.loadDict('fault_status', function () {});
        AquaMES.loadDict('severity', function () {});
        if (window.AQ_PERMS && window.AQ_PERMS.finish) {
            loadSpareParts();
        }

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-save-dispatch').on('click', saveDispatch);
        $('#btn-save-finish').on('click', saveFinish);
        $('#pending-tbody').on('click', 'button[data-act="dispatch-pending"]', function () {
            openDispatchFromPending(Number($(this).data('id')));
        });
        $('#repair-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'reassign') { openReassign(id); }
            else if (act === 'start') { startRepair(id); }
            else if (act === 'finish') { openFinish(id); }
            else if (act === 'close') { closeFault(id); }
            else if (act === 'detail') { openDetail(id); }
        });
    });
})(jQuery);
