/* 异常工序页面脚本 */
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
        AquaMES.get('/api/quality/abnormal/page', {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            woNo: $('#q-woNo').val().trim(),
            processName: $('#q-processName').val().trim(),
            abnormalType: $('#q-abnormalType').val().trim(),
            handleStatus: $('#q-handleStatus').val(),
            startDate: $('#q-startDate').val(),
            endDate: $('#q-endDate').val()
        }, function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="12" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无异常工序记录</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.abnormalId] = r;
                    var ops = '';
                    if (r.handleStatus !== 2 && window.AQ_PERMS.handle) {
                        var btnText = r.handleStatus === 0 ? '处理' : '更新处理';
                        ops += '<button class="btn btn-outline-primary btn-sm" data-act="handle" data-id="' + r.abnormalId + '">' + btnText + '</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(r.woNo) + '</span></td>' +
                        '<td>' + esc(r.productName) + '</td>' +
                        '<td><span class="aq-code">' + esc(r.processCode) + '</span> ' + esc(r.processName) + '</td>' +
                        '<td>' + esc(r.abnormalType) + '</td>' +
                        '<td class="small text-muted">' + esc(r.abnormalDesc) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.findTime) + '</td>' +
                        '<td>' + esc(r.finderName) + '</td>' +
                        '<td>' + esc(r.handlerName) + '</td>' +
                        '<td>' + dictBadge('abnormal_status', r.handleStatus) + '</td>' +
                        '<td class="small">' + esc(r.handleResult) + '</td>' +
                        '<td class="small">' + AquaMES.formatDateTime(r.closeTime) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#abnormal-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#abnormal-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#abnormal-pager'), page, loadList);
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

    function fillWorkOrderSelect() {
        var html = '<option value="">请选择已发布/生产中/已完工工单</option>';
        $.each(state.workOrders, function (i, wo) {
            html += '<option value="' + wo.woId + '">'
                + AquaMES.escapeHtml(wo.woNo + ' - ' + (wo.productName || '') + '（计划 ' + wo.planQty + '，' + woStatusText(wo.woStatus) + '）') + '</option>';
        });
        $('#abnormal-woId').html(html);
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

    function loadWoProcesses(woId, selectedProcessId, cb) {
        var $sel = $('#abnormal-processId');
        if (!woId) {
            state.processMap = {};
            $sel.html('<option value="">请先选择工单</option>');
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
                    + AquaMES.escapeHtml(p.seqNo + '. ' + p.processCode + ' ' + p.processName) + '</option>';
            });
            $sel.html(html);
            if (cb) { cb(); }
        });
    }

    function openAdd() {
        loadBaseOptions(function () {
            $('#abnormal-form')[0].reset();
            fillWorkOrderSelect();
            state.processMap = {};
            $('#abnormal-processId').html('<option value="">请先选择工单</option>');
            fillEmployeeSelect($('#abnormal-finderId'),
                state.currentEmployee ? state.currentEmployee.empId : null, '请选择发现人');
            AquaMES.showModal('abnormal-modal');
        });
    }

    function saveAbnormal() {
        var woId = $('#abnormal-woId').val();
        var processId = $('#abnormal-processId').val();
        var abnormalType = $('#abnormal-abnormalType').val().trim();
        var finderId = $('#abnormal-finderId').val();
        if (!woId) { AquaMES.toast('请选择工单', 'warning'); return; }
        if (!processId) { AquaMES.toast('请选择工序', 'warning'); return; }
        if (!abnormalType) { AquaMES.toast('请填写异常类型', 'warning'); return; }
        if (!finderId) { AquaMES.toast('请选择发现人', 'warning'); return; }
        var findTime = $('#abnormal-findTime').val();
        var dto = {
            woId: Number(woId),
            processId: Number(processId),
            abnormalType: abnormalType,
            abnormalDesc: $('#abnormal-abnormalDesc').val().trim(),
            findTime: findTime ? findTime.replace('T', ' ') : '',
            finderId: Number(finderId)
        };
        AquaMES.postJson('/api/quality/abnormal/add', dto, function () {
            AquaMES.hideModal('abnormal-modal');
            AquaMES.toast('异常工序登记成功（待处理）', 'success');
            loadList(1);
        });
    }

    function openHandle(abnormalId) {
        var r = state.rows[abnormalId];
        if (!r) { return; }
        $('#abnormal-handle-id').val(r.abnormalId);
        $('#abnormal-handle-info').html(
            '工单：' + esc(r.woNo) + '　工序：' + esc(r.processName) + '<br>' +
            '异常类型：' + esc(r.abnormalType) + '　发现人：' + esc(r.finderName) + '<br>' +
            '发现时间：' + AquaMES.formatDateTime(r.findTime) + '　当前状态：' + dictBadge('abnormal_status', r.handleStatus)
        );

        var items = AquaMES.dictItems('abnormal_status') || [];
        var statusHtml = '';
        $.each(items, function (i, d) {
            var v = Number(d.dictValue);
            if (v === 1 || v === 2) {
                statusHtml += '<option value="' + v + '">' + AquaMES.escapeHtml(d.dictLabel) + '</option>';
            }
        });
        if (!statusHtml) {
            statusHtml = '<option value="1">处理中</option><option value="2">已关闭</option>';
        }
        $('#abnormal-handle-status').html(statusHtml).val('1');

        var defaultHandler = r.handlerId || (state.currentEmployee ? state.currentEmployee.empId : null);
        fillEmployeeSelect($('#abnormal-handle-handlerId'), defaultHandler, '请选择处理人');
        $('#abnormal-handle-result').val(r.handleResult || '');
        AquaMES.showModal('abnormal-handle-modal');
    }

    function saveAbnormalHandle() {
        var abnormalId = $('#abnormal-handle-id').val();
        var handleStatus = $('#abnormal-handle-status').val();
        var handlerId = $('#abnormal-handle-handlerId').val();
        var handleResult = $('#abnormal-handle-result').val().trim();
        if (!abnormalId) { return; }
        if (!handleStatus) { AquaMES.toast('请选择处理状态', 'warning'); return; }
        if (!handlerId) { AquaMES.toast('请选择处理人', 'warning'); return; }
        if (Number(handleStatus) === 2 && !handleResult) {
            AquaMES.toast('关闭异常工序前必须填写处理结果', 'warning');
            return;
        }
        AquaMES.postJson('/api/quality/abnormal/handle', {
            abnormalId: Number(abnormalId),
            handleStatus: Number(handleStatus),
            handlerId: Number(handlerId),
            handleResult: handleResult
        }, function () {
            AquaMES.hideModal('abnormal-handle-modal');
            AquaMES.toast(Number(handleStatus) === 2 ? '异常工序已关闭' : '异常工序处理进度已更新', 'success');
            loadList();
        });
    }

    $(function () {
        AquaMES.loadDict('abnormal_status', function () {
            AquaMES.fillDictSelect($('#q-handleStatus'), 'abnormal_status', '', '全部');
        });
        loadBaseOptions(null);
        loadList(1);

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-abnormal').on('click', openAdd);
        $('#btn-save-abnormal').on('click', saveAbnormal);
        $('#btn-save-abnormal-handle').on('click', saveAbnormalHandle);
        $('#abnormal-woId').on('change', function () {
            loadWoProcesses($(this).val(), null, null);
        });
        $('#abnormal-tbody').on('click', 'button[data-act="handle"]', function () {
            openHandle(Number($(this).data('id')));
        });
    });
})(jQuery);
