/* 设备保养计划页面脚本 */
(function ($) {
    'use strict';

    var state = {
        pageNum: 1,
        pageSize: 10,
        rows: {},
        editing: null,
        executing: null,
        employees: [],
        employeesLoaded: false,
        currentEmployee: null,
        currentEmployeeLoaded: false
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

    function todayStr() {
        var d = new Date();
        return d.getFullYear() + '-' + pad2(d.getMonth() + 1) + '-' + pad2(d.getDate());
    }

    function addDays(dateStr, days) {
        if (!dateStr) { return ''; }
        var p = dateStr.split('-');
        var d = new Date(Number(p[0]), Number(p[1]) - 1, Number(p[2]));
        d.setDate(d.getDate() + Number(days));
        return d.getFullYear() + '-' + pad2(d.getMonth() + 1) + '-' + pad2(d.getDate());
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

    function fillEquipmentSelect($sel, selectedId, cb) {
        var target = selectedId === null || selectedId === undefined ? '' : String(selectedId);
        AquaMES.get('/api/equipment/equipment/options', {}, function (list) {
            var html = '<option value="">请选择设备</option>';
            $.each(list || [], function (i, e) {
                var stLabel = AquaMES.dictLabel('equipment_status', e.status) || ('状态' + e.status);
                html += '<option value="' + e.equipmentId + '"' + (String(e.equipmentId) === target ? ' selected' : '') + '>'
                    + AquaMES.escapeHtml(e.equipmentCode + ' - ' + e.equipmentName + '（' + stLabel + '）') + '</option>';
            });
            $sel.html(html);
            if (cb) { cb(); }
        });
    }

    function loadDueAlert() {
        AquaMES.get('/api/equipment/plan/page', { pageNum: 1, pageSize: 1, status: 2 }, function (page) {
            var total = page.total || 0;
            if (total > 0) {
                $('#plan-due-text').text('当前有 ' + total + ' 条保养计划已到期待保养，请及时安排执行。');
                $('#plan-due-alert').removeClass('d-none').addClass('d-flex');
            } else {
                $('#plan-due-alert').addClass('d-none').removeClass('d-flex');
            }
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            planName: $('#q-planName').val().trim(),
            equipmentKeyword: $('#q-equipmentKeyword').val().trim(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/equipment/plan/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无保养计划</td></tr>';
            } else {
                $.each(page.list, function (i, p) {
                    state.rows[p.planId] = p;
                    var ops = '';
                    if (window.AQ_PERMS.execute && p.status !== 0) {
                        ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="execute" data-id="' + p.planId + '">执行保养</button>';
                    }
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + p.planId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + p.planId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td class="fw-semibold">' + esc(p.planName) + '</td>' +
                        '<td><span class="aq-code">' + esc(p.equipmentCode) + '</span><br><span class="small">' + esc(p.equipmentName) + '</span></td>' +
                        '<td class="small">' + esc(p.content) + '</td>' +
                        '<td>' + esc(p.cycleDays) + '</td>' +
                        '<td>' + esc(p.lastDate) + '</td>' +
                        '<td class="fw-semibold">' + esc(p.nextDate) + '</td>' +
                        '<td>' + (p.ownerName ? esc(p.ownerName) + ' <span class="text-muted small">' + esc(p.ownerNo || '') + '</span>' : '<span class="text-muted">未指定</span>') + '</td>' +
                        '<td>' + dictBadge('maintenance_plan_status', p.status) + '</td>' +
                        '<td class="small text-muted">' + esc(p.remark) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#plan-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#plan-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#plan-pager'), page, loadList);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#plan-form')[0].reset();
        $('#plan-planId').val('');
        $('#plan-modal-title').text('新增保养计划');
        $('#plan-cycleDays').val('30');
        $('#plan-nextDate').val(addDays(todayStr(), 30));
        $('#plan-status').val('1');
        loadEmployees(function () {
            loadCurrentEmployee(function () {
                fillEquipmentSelect($('#plan-equipmentId'), null, function () {
                    fillEmployeeSelect($('#plan-ownerId'), state.currentEmployee ? state.currentEmployee.empId : null, '不指定负责人');
                    AquaMES.showModal('plan-modal');
                });
            });
        });
    }

    function openEdit(planId) {
        AquaMES.get('/api/equipment/plan/' + planId, {}, function (p) {
            state.editing = p;
            $('#plan-modal-title').text('修改保养计划 - ' + p.planName);
            $('#plan-planId').val(p.planId);
            $('#plan-planName').val(p.planName || '');
            $('#plan-content').val(p.content || '');
            $('#plan-cycleDays').val(p.cycleDays || 30);
            $('#plan-lastDate').val(p.lastDate || '');
            $('#plan-nextDate').val(p.nextDate || '');
            $('#plan-remark').val(p.remark || '');
            $('#plan-status').val(p.status === 0 ? '0' : '1');
            loadEmployees(function () {
                fillEmployeeSelect($('#plan-ownerId'), p.ownerId, '不指定负责人');
                fillEquipmentSelect($('#plan-equipmentId'), p.equipmentId, function () {
                    AquaMES.showModal('plan-modal');
                });
            });
        });
    }

    function recalcNextDate() {
        var last = $('#plan-lastDate').val();
        var cycle = parseInt($('#plan-cycleDays').val(), 10);
        if (!cycle || cycle <= 0) {
            return;
        }
        if (last) {
            $('#plan-nextDate').val(addDays(last, cycle));
        } else {
            // 未填写上次保养日期时，后端按“今天 + 周期”推导，前端同步重算
            $('#plan-nextDate').val(addDays(todayStr(), cycle));
        }
    }

    function savePlan() {
        var isEdit = !!state.editing;
        var equipmentId = $('#plan-equipmentId').val();
        var planName = $('#plan-planName').val().trim();
        var cycleDays = parseInt($('#plan-cycleDays').val(), 10);
        var lastDate = $('#plan-lastDate').val();
        var nextDate = $('#plan-nextDate').val();
        if (!equipmentId) { AquaMES.toast('请选择设备', 'warning'); return; }
        if (!planName) { AquaMES.toast('请输入计划名称', 'warning'); return; }
        if (!cycleDays || cycleDays <= 0) { AquaMES.toast('保养周期必须大于 0 天', 'warning'); return; }
        if (lastDate && nextDate && nextDate !== addDays(lastDate, cycleDays)) {
            AquaMES.toast('下次保养日期必须等于上次保养日期加保养周期（' + addDays(lastDate, cycleDays) + '）', 'warning');
            return;
        }
        if (!lastDate) {
            var expectedNext = addDays(todayStr(), cycleDays);
            if (!nextDate) {
                AquaMES.toast('请选择下次保养日期', 'warning');
                return;
            }
            if (nextDate !== expectedNext) {
                AquaMES.toast('未填写上次保养日期时，下次保养日期必须为今天加保养周期（' + expectedNext + '）', 'warning');
                return;
            }
        }
        var dto = {
            planId: isEdit ? state.editing.planId : null,
            equipmentId: Number(equipmentId),
            planName: planName,
            content: $('#plan-content').val().trim(),
            cycleDays: cycleDays,
            lastDate: lastDate || null,
            nextDate: nextDate || null,
            ownerId: $('#plan-ownerId').val() ? Number($('#plan-ownerId').val()) : null,
            status: parseInt($('#plan-status').val(), 10),
            remark: $('#plan-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/equipment/plan/edit' : '/api/equipment/plan/add', dto, function () {
            AquaMES.hideModal('plan-modal');
            AquaMES.toast(isEdit ? '保养计划修改成功' : '保养计划新增成功', 'success');
            loadList(isEdit ? state.pageNum : 1);
            loadDueAlert();
        });
    }

    function openExecute(planId) {
        var p = state.rows[planId];
        if (!p) { return; }
        state.executing = p;
        $('#plan-execute-form')[0].reset();
        $('#plan-execute-planId').val(p.planId);
        $('#plan-execute-info').html(
            '计划：<span class="fw-semibold">' + esc(p.planName) + '</span>　设备：' + esc(p.equipmentCode + ' ' + p.equipmentName) + '<br>' +
            '周期：' + esc(p.cycleDays) + ' 天　上次保养：' + esc(p.lastDate) + '　下次保养：' + esc(p.nextDate)
        );
        $('#plan-execute-doneDate').val(todayStr());
        $('#plan-execute-result').val('合格');
        loadEmployees(function () {
            loadCurrentEmployee(function () {
                fillEmployeeSelect($('#plan-execute-executorId'),
                    state.currentEmployee ? state.currentEmployee.empId : null, '请选择执行人');
                AquaMES.showModal('plan-execute-modal');
            });
        });
    }

    function saveExecute() {
        var planId = $('#plan-execute-planId').val();
        var doneDate = $('#plan-execute-doneDate').val();
        var executorId = $('#plan-execute-executorId').val();
        var result = $('#plan-execute-result').val();
        var costText = $('#plan-execute-cost').val();
        if (!planId) { return; }
        if (!doneDate) { AquaMES.toast('请选择保养日期', 'warning'); return; }
        if (!executorId) { AquaMES.toast('请选择执行人', 'warning'); return; }
        if (!result) { AquaMES.toast('请选择保养结果', 'warning'); return; }
        if (costText !== '' && Number(costText) < 0) { AquaMES.toast('保养费用不能为负数', 'warning'); return; }
        var dto = {
            planId: Number(planId),
            doneDate: doneDate,
            executorId: Number(executorId),
            result: result,
            cost: costText === '' ? null : Number(costText),
            remark: $('#plan-execute-remark').val().trim()
        };
        var cycleStart = state.executing && state.executing.lastDate
            ? state.executing.lastDate
            : (state.executing && state.executing.nextDate && state.executing.cycleDays
                ? addDays(state.executing.nextDate, -state.executing.cycleDays) : '');
        var isBackfill = !!cycleStart && doneDate < cycleStart;
        AquaMES.postJson('/api/equipment/plan/execute', dto, function () {
            AquaMES.hideModal('plan-execute-modal');
            AquaMES.toast(isBackfill
                ? '历史保养已补录，已生成保养记录，当前计划排程保持不变'
                : '保养执行成功，已生成保养记录', 'success');
            loadList();
            loadDueAlert();
        });
    }

    function deletePlan(planId) {
        var p = state.rows[planId];
        if (!p) { return; }
        AquaMES.confirmAction('确定删除保养计划“' + p.planName + '”吗？已有保养记录的计划不能删除。', function () {
            AquaMES.postForm('/api/equipment/plan/delete', { planId: planId }, function () {
                AquaMES.toast('保养计划已删除', 'success');
                loadList();
                loadDueAlert();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('maintenance_plan_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'maintenance_plan_status', '', '全部');
            loadList(1);
        });
        AquaMES.loadDict('equipment_status', function () {});
        loadEmployees(function () {});
        loadCurrentEmployee(function () {});
        loadDueAlert();

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#btn-due-filter').on('click', function () {
            $('#q-status').val('2');
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-plan').on('click', openAdd);
        $('#btn-save-plan').on('click', savePlan);
        $('#btn-save-execute').on('click', saveExecute);
        $('#plan-lastDate, #plan-cycleDays').on('change', recalcNextDate);
        $('#plan-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') { openEdit(id); }
            else if (act === 'execute') { openExecute(id); }
            else if (act === 'del') { deletePlan(id); }
        });
    });
})(jQuery);
