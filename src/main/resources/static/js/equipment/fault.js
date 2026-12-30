/* 设备故障上报页面脚本 */
(function ($) {
    'use strict';

    var state = {
        pageNum: 1,
        pageSize: 10,
        rows: {},
        employees: [],
        employeesLoaded: false,
        currentEmployee: null,
        currentEmployeeLoaded: false,
        repairers: null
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

    function pad2(n) {
        return n < 10 ? '0' + n : String(n);
    }

    function nowInputValue() {
        var d = new Date();
        return d.getFullYear() + '-' + pad2(d.getMonth() + 1) + '-' + pad2(d.getDate())
            + 'T' + pad2(d.getHours()) + ':' + pad2(d.getMinutes());
    }

    function loadEmployees(cb) {
        if (state.employeesLoaded) {
            if (cb) { cb(); }
            return;
        }
        AquaMES.get('/api/base/employee/options', {}, function (list) {
            state.employees = $.grep(list || [], function (e) { return e.status === 0; });
            state.employeesLoaded = true;
            if (cb) { cb(); }
        });
    }

    function loadCurrentEmployee(cb) {
        if (state.currentEmployeeLoaded) {
            if (cb) { cb(); }
            return;
        }
        AquaMES.get('/api/equipment/options/currentEmployee', {}, function (emp) {
            state.currentEmployee = emp || null;
            state.currentEmployeeLoaded = true;
            if (cb) { cb(); }
        });
    }

    function fillEmployeeSelect($sel, selectedId, placeholder) {
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        var html = '<option value="">' + AquaMES.escapeHtml(placeholder) + '</option>';
        $.each(state.employees, function (i, e) {
            html += '<option value="' + e.empId + '"' + (String(e.empId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(e.empNo + ' - ' + e.empName + (e.post ? '（' + e.post + '）' : '')) + '</option>';
        });
        $sel.html(html);
    }

    function loadEquipmentOptions(cb) {
        AquaMES.get('/api/equipment/equipment/options', {}, function (list) {
            var html = '<option value="">请选择故障设备</option>';
            $.each(list || [], function (i, e) {
                if (e.status === 3 || e.status === 4) { return; }
                var stLabel = AquaMES.dictLabel('equipment_status', e.status) || ('状态' + e.status);
                html += '<option value="' + e.equipmentId + '">'
                    + AquaMES.escapeHtml(e.equipmentCode + ' - ' + e.equipmentName + '（' + stLabel + '）') + '</option>';
            });
            cb(html);
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            faultNo: $('#q-faultNo').val().trim(),
            equipmentKeyword: $('#q-equipmentKeyword').val().trim(),
            severity: $('#q-severity').val(),
            status: $('#q-status').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/equipment/fault/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="9" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无故障上报记录</td></tr>';
            } else {
                $.each(page.list, function (i, f) {
                    state.rows[f.faultId] = f;
                    var ops = '';
                    if (f.status === 0 && window.AQ_PERMS.dispatch) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="dispatch" data-id="' + f.faultId + '">派工</button>';
                    }
                    ops += '<button class="btn btn-outline-secondary btn-sm" data-act="detail" data-id="' + f.faultId + '">详情</button>';
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(f.faultNo) + '</span></td>' +
                        '<td><span class="aq-code">' + esc(f.equipmentCode) + '</span> <span class="small">' + esc(f.equipmentName) + '</span></td>' +
                        '<td class="small">' + esc(f.faultDesc) + '</td>' +
                        '<td>' + dictBadge('severity', f.severity) + '</td>' +
                        '<td>' + esc(f.reporterName) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(f.reportTime) + '</td>' +
                        '<td>' + dictBadge('fault_status', f.status) + '</td>' +
                        '<td class="small text-muted">' + esc(f.remark) + '</td>' +
                        '<td class="text-end aq-actions">' + ops + '</td>' +
                        '</tr>';
                });
            }
            $('#fault-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#fault-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#fault-pager'), page, loadList);
        });
    }

    function openAdd() {
        $('#fault-form')[0].reset();
        $('#fault-reportTime').val(nowInputValue());
        AquaMES.fillDictSelect($('#fault-severity'), 'severity', '1', null);
        loadEmployees(function () {
            loadCurrentEmployee(function () {
                fillEmployeeSelect($('#fault-reporterId'),
                    state.currentEmployee ? state.currentEmployee.empId : null, '请选择上报人');
                loadEquipmentOptions(function (html) {
                    $('#fault-equipmentId').html(html);
                    AquaMES.showModal('fault-modal');
                });
            });
        });
    }

    function saveFault() {
        var equipmentId = $('#fault-equipmentId').val();
        var faultDesc = $('#fault-faultDesc').val().trim();
        var severity = $('#fault-severity').val();
        var reporterId = $('#fault-reporterId').val();
        var reportTime = $('#fault-reportTime').val();
        if (!equipmentId) { AquaMES.toast('请选择故障设备', 'warning'); return; }
        if (!faultDesc) { AquaMES.toast('请输入故障描述', 'warning'); return; }
        if (!severity) { AquaMES.toast('请选择紧急程度', 'warning'); return; }
        if (!reporterId) { AquaMES.toast('请选择上报人', 'warning'); return; }
        var dto = {
            equipmentId: Number(equipmentId),
            faultDesc: faultDesc,
            severity: Number(severity),
            reporterId: Number(reporterId),
            reportTime: reportTime ? reportTime.replace('T', ' ') : '',
            remark: $('#fault-remark').val().trim()
        };
        AquaMES.postJson('/api/equipment/fault/add', dto, function () {
            AquaMES.hideModal('fault-modal');
            AquaMES.toast('故障上报成功（待派工）', 'success');
            loadList(1);
        });
    }

    function openDetail(faultId) {
        var f = state.rows[faultId];
        if (!f) { return; }
        var rows = [
            ['故障单号', '<span class="aq-code">' + esc(f.faultNo) + '</span>'],
            ['设备', esc(f.equipmentCode) + ' ' + esc(f.equipmentName) + (f.orgName ? '（' + esc(f.orgName) + '）' : '')],
            ['故障描述', esc(f.faultDesc)],
            ['紧急程度', dictBadge('severity', f.severity)],
            ['故障状态', dictBadge('fault_status', f.status)],
            ['上报人', esc(f.reporterName) + (f.reporterNo ? ' <span class="text-muted small">' + esc(f.reporterNo) + '</span>' : '')],
            ['上报时间', AquaMES.formatDateTime(f.reportTime)],
            ['备注', esc(f.remark)]
        ];
        var html = '<table class="table table-sm mb-0"><tbody>';
        $.each(rows, function (i, r) {
            html += '<tr><th class="text-muted" style="width:110px;">' + r[0] + '</th><td>' + r[1] + '</td></tr>';
        });
        html += '</tbody></table>';
        $('#fault-detail-body').html(html);
        AquaMES.showModal('fault-detail-modal');
    }

    function ensureRepairers(cb) {
        if (state.repairers !== null) {
            cb(state.repairers);
            return;
        }
        AquaMES.get('/api/equipment/options/repairers', {}, function (list) {
            state.repairers = list || [];
            cb(state.repairers);
        });
    }

    function fillRepairerSelect($sel, selectedId) {
        ensureRepairers(function (list) {
            var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
            var html = '<option value="">请选择维修人</option>';
            $.each(list, function (i, e) {
                html += '<option value="' + e.empId + '"' + (String(e.empId) === target ? ' selected' : '') + '>'
                    + AquaMES.escapeHtml(e.empNo + ' - ' + e.empName + (e.post ? '（' + e.post + '）' : '')) + '</option>';
            });
            $sel.html(html);
        });
    }

    function openDispatch(faultId) {
        var f = state.rows[faultId];
        if (!f) { return; }
        $('#fault-dispatch-form')[0].reset();
        $('#fault-dispatch-faultId').val(f.faultId);
        $('#fault-dispatch-info').html(
            '故障单：<span class="aq-code">' + esc(f.faultNo) + '</span>　设备：' + esc(f.equipmentCode + ' ' + f.equipmentName) + '<br>' +
            '故障描述：' + esc(f.faultDesc) + '　紧急程度：' + dictBadge('severity', f.severity)
        );
        fillRepairerSelect($('#fault-dispatch-repairerId'), null);
        AquaMES.showModal('fault-dispatch-modal');
    }

    function saveDispatch() {
        var faultId = $('#fault-dispatch-faultId').val();
        var repairerId = $('#fault-dispatch-repairerId').val();
        if (!faultId) { return; }
        if (!repairerId) { AquaMES.toast('请选择维修人', 'warning'); return; }
        AquaMES.postJson('/api/equipment/repair/dispatch', {
            faultId: Number(faultId),
            repairerId: Number(repairerId),
            reassignReason: null
        }, function () {
            AquaMES.hideModal('fault-dispatch-modal');
            AquaMES.toast('派工成功，等待维修员开工', 'success');
            loadList();
        });
    }

    $(function () {
        AquaMES.loadDict('severity', function () {});
        AquaMES.loadDict('fault_status', function () {});
        AquaMES.loadDict('equipment_status', function () {
            AquaMES.loadDict('severity', function () {
                AquaMES.fillDictSelect($('#q-severity'), 'severity', '', '全部');
                AquaMES.loadDict('fault_status', function () {
                    AquaMES.fillDictSelect($('#q-status'), 'fault_status', '', '全部');
                    loadList(1);
                });
            });
        });
        loadEmployees(function () {});
        loadCurrentEmployee(function () {});

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-fault').on('click', openAdd);
        $('#btn-save-fault').on('click', saveFault);
        $('#btn-save-fault-dispatch').on('click', saveDispatch);
        $('#fault-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'detail') { openDetail(id); }
            else if (act === 'dispatch') { openDispatch(id); }
        });
    });
})(jQuery);
