/* 残次品管理页面脚本 */
(function ($) {
    'use strict';

    var state = {
        pageNum: 1,
        pageSize: 10,
        rows: {},
        workOrders: [],
        employees: [],
        currentEmployee: null,
        processMap: {}
    };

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

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function woStatusText(status) {
        if (status === 1) { return '已发布'; }
        if (status === 2) { return '生产中'; }
        if (status === 3) { return '已完工'; }
        return '';
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/quality/defect/page', {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            defectNo: $('#q-defectNo').val().trim(),
            woNo: $('#q-woNo').val().trim(),
            processName: $('#q-processName').val().trim(),
            empName: $('#q-empName').val().trim(),
            defectType: $('#q-defectType').val().trim(),
            handleStatus: $('#q-handleStatus').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        }, function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="13" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无残次品记录</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.defectId] = r;
                    var ops = '';
                    if (r.handleStatus === 0 && window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm" data-act="handle" data-id="' + r.defectId + '">处理</button>';
                    }
                    if (r.handleStatus === 0 && window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="delete" data-id="' + r.defectId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.defectNo) + '</span></td>' +
                        '<td><span class="aq-code">' + esc(r.woNo) + '</span></td>' +
                        '<td>' + esc(r.productName) + '</td>' +
                        '<td><span class="aq-code">' + esc(r.processCode) + '</span> ' + esc(r.processName) + '</td>' +
                        '<td>' + esc(r.empName) + (r.empNo ? ' <span class="text-muted small">' + esc(r.empNo) + '</span>' : '') + '</td>' +
                        '<td>' + esc(r.defectQty) + '</td>' +
                        '<td>' + esc(r.defectType) + '</td>' +
                        '<td>' + esc(r.handleMethod) + '</td>' +
                        '<td>' + dictBadge('defect_handle_status', r.handleStatus) + '</td>' +
                        '<td>' + esc(r.reporterName) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.reportTime) + '</td>' +
                        '<td class="small text-muted">' + esc(r.remark) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#defect-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#defect-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#defect-pager'), page, loadList);
        });
    }

    function loadBaseOptions(cb) {
        var pending = 3;
        var finished = false;
        function done() {
            if (--pending === 0 && !finished) {
                finished = true;
                if (cb) { cb(); }
            }
        }
        AquaMES.get('/api/quality/options/workOrders', {}, function (list) {
            state.workOrders = list || [];
            done();
        });
        AquaMES.get('/api/base/employee/options', {}, function (list) {
            state.employees = $.grep(list || [], function (e) { return e.status === 0; });
            done();
        });
        AquaMES.get('/api/quality/options/currentEmployee', {}, function (emp) {
            state.currentEmployee = emp || null;
            done();
        });
    }

    function fillWorkOrderSelect(selectedId) {
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        var html = '<option value="">请选择已发布/生产中/已完工工单</option>';
        $.each(state.workOrders, function (i, wo) {
            html += '<option value="' + wo.woId + '"' + (String(wo.woId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(wo.woNo + ' - ' + (wo.productName || '') + '（计划 ' + wo.planQty + '，' + woStatusText(wo.woStatus) + '）') + '</option>';
        });
        $('#defect-woId').html(html);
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

    function updateReportedHint() {
        var pid = $('#defect-processId').val();
        var p = state.processMap[pid];
        if (p) {
            $('#defect-reportedHint').text('本工序累计报工总片数：' + (p.finishQty === null || p.finishQty === undefined ? 0 : p.finishQty) + ' 片，残次品数量不能超过该数量');
        } else {
            $('#defect-reportedHint').text('');
        }
    }

    function loadWoProcesses(woId, selectedProcessId, cb) {
        var $sel = $('#defect-processId');
        if (!woId) {
            state.processMap = {};
            $sel.html('<option value="">请先选择工单</option>');
            updateReportedHint();
            if (cb) { cb(); }
            return;
        }
        $sel.html('<option value="">加载中...</option>');
        AquaMES.get('/api/production/options/woProcesses', { woId: woId, activeOnly: false }, function (list) {
            state.processMap = {};
            var target = selectedProcessId === null || selectedProcessId === undefined ? '' : String(selectedProcessId);
            var html = '<option value="">请选择工序</option>';
            $.each(list || [], function (i, p) {
                state.processMap[p.processId] = p;
                html += '<option value="' + p.processId + '"' + (String(p.processId) === target ? ' selected' : '') + '>'
                    + AquaMES.escapeHtml(p.seqNo + '. ' + p.processCode + ' ' + p.processName
                        + '（计划 ' + p.planQty + '，已报工 ' + (p.finishQty || 0) + '）') + '</option>';
            });
            $sel.html(html);
            updateReportedHint();
            if (cb) { cb(); }
        });
    }

    function openAdd() {
        loadBaseOptions(function () {
            $('#defect-form')[0].reset();
            fillWorkOrderSelect(null);
            state.processMap = {};
            $('#defect-processId').html('<option value="">请先选择工单</option>');
            $('#defect-reportedHint').text('');
            fillEmployeeSelect($('#defect-empId'), null, '请选择责任员工');
            fillEmployeeSelect($('#defect-reporterId'),
                state.currentEmployee ? state.currentEmployee.empId : null, '请选择上报人');
            AquaMES.showModal('defect-modal');
        });
    }

    function saveDefect() {
        var woId = $('#defect-woId').val();
        var processId = $('#defect-processId').val();
        var empId = $('#defect-empId').val();
        var qty = $('#defect-defectQty').val();
        var defectType = $('#defect-defectType').val().trim();
        var handleMethod = $('#defect-handleMethod').val().trim();
        var reporterId = $('#defect-reporterId').val();
        if (!woId) { AquaMES.toast('请选择工单', 'warning'); return; }
        if (!processId) { AquaMES.toast('请选择工序', 'warning'); return; }
        if (!empId) { AquaMES.toast('请选择责任员工', 'warning'); return; }
        if (!qty || Number(qty) <= 0) { AquaMES.toast('请输入大于 0 的残次品数量', 'warning'); return; }
        if (!defectType) { AquaMES.toast('请填写缺陷类型', 'warning'); return; }
        if (!handleMethod) { AquaMES.toast('请填写处理方式', 'warning'); return; }
        if (!reporterId) { AquaMES.toast('请选择上报人', 'warning'); return; }

        var wop = state.processMap[processId];
        if (wop && Number(qty) > Number(wop.finishQty || 0)) {
            AquaMES.toast('残次品数量不能超过本工序累计报工总片数 ' + (wop.finishQty || 0) + ' 片，请核对', 'warning');
            return;
        }
        var reportTime = $('#defect-reportTime').val();
        var dto = {
            woId: Number(woId),
            processId: Number(processId),
            empId: Number(empId),
            defectQty: Number(qty),
            defectType: defectType,
            handleMethod: handleMethod,
            reporterId: Number(reporterId),
            reportTime: reportTime ? reportTime.replace('T', ' ') : '',
            remark: $('#defect-remark').val().trim()
        };
        AquaMES.postJson('/api/quality/defect/add', dto, function () {
            AquaMES.hideModal('defect-modal');
            AquaMES.toast('残次品登记成功（待处理）', 'success');
            loadList(1);
        });
    }

    function openHandle(defectId) {
        var r = state.rows[defectId];
        if (!r) { return; }
        $('#defect-handle-id').val(r.defectId);
        $('#defect-handle-info').html(
            '单号：<span class="aq-code">' + esc(r.defectNo) + '</span>　工单：' + esc(r.woNo) + '　工序：' + esc(r.processName) + '<br>' +
            '责任员工：' + esc(r.empName) + '　数量：' + esc(r.defectQty) + '　缺陷类型：' + esc(r.defectType)
        );
        var items = AquaMES.dictItems('defect_handle_status') || [];
        var html = '';
        $.each(items, function (i, d) {
            var v = Number(d.dictValue);
            if (v === 1 || v === 2) {
                html += '<option value="' + v + '">' + AquaMES.escapeHtml(d.dictLabel) + '</option>';
            }
        });
        if (!html) {
            html = '<option value="1">已处理</option><option value="2">已报废</option>';
        }
        $('#defect-handle-status').html(html);
        $('#defect-handle-method').val(r.handleMethod || '');
        $('#defect-handle-remark').val(r.remark || '');
        AquaMES.showModal('defect-handle-modal');
    }

    function saveDefectHandle() {
        var defectId = $('#defect-handle-id').val();
        var handleStatus = $('#defect-handle-status').val();
        if (!defectId) { return; }
        if (!handleStatus) { AquaMES.toast('请选择处理结果', 'warning'); return; }
        var dto = {
            defectId: Number(defectId),
            handleStatus: Number(handleStatus),
            handleMethod: $('#defect-handle-method').val().trim(),
            remark: $('#defect-handle-remark').val().trim()
        };
        AquaMES.postJson('/api/quality/defect/handle', dto, function () {
            AquaMES.hideModal('defect-handle-modal');
            AquaMES.toast('残次品处理完成', 'success');
            loadList();
        });
    }

    function deleteDefect(defectId) {
        var r = state.rows[defectId];
        if (!r) { return; }
        AquaMES.confirmAction('确定删除残次品记录 ' + r.defectNo + ' 吗？仅待处理记录可删除，删除后不可恢复。', function () {
            AquaMES.postForm('/api/quality/defect/delete', { defectId: defectId }, function () {
                AquaMES.toast('残次品记录已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('defect_handle_status', function () {
            AquaMES.fillDictSelect($('#q-handleStatus'), 'defect_handle_status', '', '全部');
        });
        loadList(1);

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-defect').on('click', openAdd);
        $('#btn-save-defect').on('click', saveDefect);
        $('#btn-save-defect-handle').on('click', saveDefectHandle);
        $('#defect-woId').on('change', function () {
            loadWoProcesses($(this).val(), null, null);
        });
        $('#defect-processId').on('change', updateReportedHint);
        $('#defect-tbody').on('click', 'button[data-act="handle"]', function () {
            openHandle(Number($(this).data('id')));
        });
        $('#defect-tbody').on('click', 'button[data-act="delete"]', function () {
            deleteDefect(Number($(this).data('id')));
        });
    });
})(jQuery);
