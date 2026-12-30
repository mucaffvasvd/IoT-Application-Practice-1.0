/* 违规记录页面脚本 */
(function ($) {
    'use strict';

    var state = {
        pageNum: 1,
        pageSize: 10,
        rows: {},
        workOrders: [],
        employees: [],
        stations: [],
        currentEmployee: null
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
        AquaMES.get('/api/quality/violation/page', {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            woNo: $('#q-woNo').val().trim(),
            stationName: $('#q-stationName').val().trim(),
            empName: $('#q-empName').val().trim(),
            violationType: $('#q-violationType').val().trim(),
            status: $('#q-status').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        }, function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="11" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无违规记录</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.violationId] = r;
                    var ops = '';
                    if (r.status === 0 && window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm" data-act="handle" data-id="' + r.violationId + '">处理</button>';
                    }
                    if (r.status === 0 && window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="delete" data-id="' + r.violationId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.woNo) + '</span></td>' +
                        '<td>' + esc(r.productName) + '</td>' +
                        '<td>' + esc(r.stationName) + (r.stationCode ? ' <span class="text-muted small">' + esc(r.stationCode) + '</span>' : '') + '</td>' +
                        '<td>' + esc(r.empName) + (r.empNo ? ' <span class="text-muted small">' + esc(r.empNo) + '</span>' : '') + '</td>' +
                        '<td>' + esc(r.violationType) + '</td>' +
                        '<td class="small text-muted">' + esc(r.violationDesc) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.violationTime) + '</td>' +
                        '<td>' + esc(r.recorderName) + '</td>' +
                        '<td class="small">' + esc(r.handleResult) + '</td>' +
                        '<td>' + dictBadge('violation_status', r.status) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#violation-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#violation-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#violation-pager'), page, loadList);
        });
    }

    function loadBaseOptions(cb) {
        var pending = 4;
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
        AquaMES.get('/api/base/org/options', {}, function (list) {
            state.stations = $.grep(list || [], function (o) {
                return o.orgType === 5 && o.status === 0;
            });
            done();
        });
        AquaMES.get('/api/quality/options/currentEmployee', {}, function (emp) {
            state.currentEmployee = emp || null;
            done();
        });
    }

    function fillWorkOrderSelect() {
        var html = '<option value="">请选择已发布/生产中/已完工工单</option>';
        $.each(state.workOrders, function (i, wo) {
            html += '<option value="' + wo.woId + '">'
                + AquaMES.escapeHtml(wo.woNo + ' - ' + (wo.productName || '') + '（计划 ' + wo.planQty + '，' + woStatusText(wo.woStatus) + '）') + '</option>';
        });
        $('#violation-woId').html(html);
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

    function fillStationSelect() {
        var html = '<option value="">请选择工站</option>';
        $.each(state.stations, function (i, o) {
            html += '<option value="' + o.orgId + '">'
                + AquaMES.escapeHtml(o.orgCode + ' - ' + o.orgName) + '</option>';
        });
        if (state.stations.length === 0) {
            html += '<option value="" disabled>暂无启用的工站</option>';
        }
        $('#violation-stationId').html(html);
    }

    function openAdd() {
        loadBaseOptions(function () {
            $('#violation-form')[0].reset();
            fillWorkOrderSelect();
            fillStationSelect();
            fillEmployeeSelect($('#violation-empId'), null, '请选择违规员工');
            fillEmployeeSelect($('#violation-recorderId'),
                state.currentEmployee ? state.currentEmployee.empId : null, '请选择记录人');
            AquaMES.showModal('violation-modal');
        });
    }

    function saveViolation() {
        var woId = $('#violation-woId').val();
        var stationId = $('#violation-stationId').val();
        var empId = $('#violation-empId').val();
        var violationType = $('#violation-violationType').val().trim();
        var recorderId = $('#violation-recorderId').val();
        if (!woId) { AquaMES.toast('请选择工单', 'warning'); return; }
        if (!stationId) { AquaMES.toast('请选择工站', 'warning'); return; }
        if (!empId) { AquaMES.toast('请选择违规员工', 'warning'); return; }
        if (!violationType) { AquaMES.toast('请填写违规类型', 'warning'); return; }
        if (!recorderId) { AquaMES.toast('请选择记录人', 'warning'); return; }
        var violationTime = $('#violation-violationTime').val();
        var dto = {
            woId: Number(woId),
            stationId: Number(stationId),
            empId: Number(empId),
            violationType: violationType,
            violationDesc: $('#violation-violationDesc').val().trim(),
            violationTime: violationTime ? violationTime.replace('T', ' ') : '',
            recorderId: Number(recorderId)
        };
        AquaMES.postJson('/api/quality/violation/add', dto, function () {
            AquaMES.hideModal('violation-modal');
            AquaMES.toast('违规记录登记成功（待处理）', 'success');
            loadList(1);
        });
    }

    function openHandle(violationId) {
        var r = state.rows[violationId];
        if (!r) { return; }
        $('#violation-handle-id').val(r.violationId);
        $('#violation-handle-info').html(
            '工单：' + esc(r.woNo) + '　工站：' + esc(r.stationName) + '<br>' +
            '员工：' + esc(r.empName) + '　违规类型：' + esc(r.violationType) + '<br>' +
            '违规说明：' + esc(r.violationDesc)
        );
        $('#violation-handle-result').val('');
        AquaMES.showModal('violation-handle-modal');
    }

    function saveViolationHandle() {
        var violationId = $('#violation-handle-id').val();
        var handleResult = $('#violation-handle-result').val().trim();
        if (!violationId) { return; }
        if (!handleResult) { AquaMES.toast('请填写处理结果', 'warning'); return; }
        AquaMES.postJson('/api/quality/violation/handle', {
            violationId: Number(violationId),
            handleResult: handleResult
        }, function () {
            AquaMES.hideModal('violation-handle-modal');
            AquaMES.toast('违规记录处理完成', 'success');
            loadList();
        });
    }

    function deleteViolation(violationId) {
        var r = state.rows[violationId];
        if (!r) { return; }
        AquaMES.confirmAction('确定删除违规记录（' + r.empName + ' - ' + r.violationType + '）吗？仅待处理记录可删除，删除后不可恢复。', function () {
            AquaMES.postForm('/api/quality/violation/delete', { violationId: violationId }, function () {
                AquaMES.toast('违规记录已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('violation_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'violation_status', '', '全部');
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
        $('#btn-add-violation').on('click', openAdd);
        $('#btn-save-violation').on('click', saveViolation);
        $('#btn-save-violation-handle').on('click', saveViolationHandle);
        $('#violation-tbody').on('click', 'button[data-act="handle"]', function () {
            openHandle(Number($(this).data('id')));
        });
        $('#violation-tbody').on('click', 'button[data-act="delete"]', function () {
            deleteViolation(Number($(this).data('id')));
        });
    });
})(jQuery);
