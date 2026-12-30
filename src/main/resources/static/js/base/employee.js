/* 员工档案页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, orgs: [], editing: null };

    function orgLabel(o) {
        var depth = o.ancestors ? Math.max(0, String(o.ancestors).split(',').length - 1) : 0;
        var prefix = new Array(depth + 1).join('　　');
        var typeName = AquaMES.dictLabel('org_type', o.orgType);
        return prefix + (depth > 0 ? '└ ' : '') + o.orgName + (typeName ? '（' + typeName + '）' : '');
    }

    function loadOrgs() {
        AquaMES.get('/api/base/org/options', {}, function (list) {
            state.orgs = list || [];
            var searchHtml = '<option value="">全部</option>';
            var formHtml = '<option value="">请选择所属组织</option>';
            var stationHtml = '<option value="">不指定默认工位</option>';
            $.each(state.orgs, function (i, o) {
                var label = AquaMES.escapeHtml(orgLabel(o));
                searchHtml += '<option value="' + o.orgId + '">' + label + '</option>';
                if (o.status === 0) {
                    formHtml += '<option value="' + o.orgId + '">' + label + '</option>';
                }
                if (o.orgType === 6 && o.status === 0) {
                    stationHtml += '<option value="' + o.orgId + '">' + label + '</option>';
                }
            });
            $('#q-orgId').html(searchHtml);
            $('#emp-orgId').html(formHtml);
            $('#emp-stationId').html(stationHtml);
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            empNo: $('#q-empNo').val().trim(),
            empName: $('#q-empName').val().trim(),
            orgId: $('#q-orgId').val(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/base/employee/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="11" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无员工数据</td></tr>';
            } else {
                $.each(page.list, function (i, e) {
                    state.rows[e.empId] = e;
                    var statusBadge = e.status === 0
                        ? '<span class="badge text-bg-success">在职</span>'
                        : '<span class="badge text-bg-secondary">离职</span>';
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + e.empId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + e.empId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(e.empNo) + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(e.empName) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(AquaMES.dictLabel('gender', e.gender) || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(e.cardNo || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(e.phone || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(e.post || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(e.orgName || '-') + '</td>' +
                        '<td>' + (e.stationName
                            ? '<span class="aq-code">' + AquaMES.escapeHtml(e.stationCode || '') + '</span> ' + AquaMES.escapeHtml(e.stationName)
                            : '<span class="text-muted">未指定</span>') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(e.hireDate || '-') + '</td>' +
                        '<td>' + statusBadge + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#emp-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#emp-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#emp-pager'), page, loadList);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#emp-form')[0].reset();
        $('#emp-empId').val('');
        $('#emp-modal-title').text('新增员工');
        $('#emp-gender').val('0');
        $('#emp-status').val('0');
        AquaMES.showModal('emp-modal');
    }

    function openEdit(empId) {
        AquaMES.get('/api/base/employee/' + empId, {}, function (e) {
            state.editing = e;
            $('#emp-modal-title').text('修改员工 - ' + e.empName);
            $('#emp-empId').val(e.empId);
            $('#emp-empNo').val(e.empNo || '');
            $('#emp-empName').val(e.empName || '');
            $('#emp-gender').val(String(e.gender === null || e.gender === undefined ? 0 : e.gender));
            $('#emp-cardNo').val(e.cardNo || '');
            $('#emp-phone').val(e.phone || '');
            $('#emp-post').val(e.post || '');
            $('#emp-orgId').val(e.orgId ? String(e.orgId) : '');
            $('#emp-stationId').val(e.stationId ? String(e.stationId) : '');
            $('#emp-hireDate').val(e.hireDate || '');
            $('#emp-status').val(String(e.status === null || e.status === undefined ? 0 : e.status));
            AquaMES.showModal('emp-modal');
        });
    }

    function saveEmp() {
        var isEdit = !!state.editing;
        var empNo = $('#emp-empNo').val().trim();
        var empName = $('#emp-empName').val().trim();
        var orgId = $('#emp-orgId').val();
        if (!empNo) { AquaMES.toast('请输入工号', 'warning'); return; }
        if (!empName) { AquaMES.toast('请输入姓名', 'warning'); return; }
        if (!orgId) { AquaMES.toast('请选择所属组织', 'warning'); return; }
        var hireDate = $('#emp-hireDate').val();
        var stationId = $('#emp-stationId').val();
        var dto = {
            empId: isEdit ? state.editing.empId : null,
            empNo: empNo,
            empName: empName,
            gender: parseInt($('#emp-gender').val(), 10),
            cardNo: $('#emp-cardNo').val().trim(),
            phone: $('#emp-phone').val().trim(),
            post: $('#emp-post').val().trim(),
            orgId: Number(orgId),
            stationId: stationId ? Number(stationId) : null,
            hireDate: hireDate || null,
            status: parseInt($('#emp-status').val(), 10)
        };
        AquaMES.postJson(isEdit ? '/api/base/employee/edit' : '/api/base/employee/add', dto, function () {
            AquaMES.hideModal('emp-modal');
            AquaMES.toast(isEdit ? '员工修改成功' : '员工新增成功', 'success');
            loadList();
        });
    }

    function deleteEmp(empId) {
        var e = state.rows[empId];
        if (!e) { return; }
        AquaMES.confirmAction('确定删除员工“' + e.empName + '（' + e.empNo + '）”吗？删除后其工位绑定一并清除。', function () {
            AquaMES.postForm('/api/base/employee/delete', { empId: empId }, function () {
                AquaMES.toast('员工已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('gender', function () {
            AquaMES.fillDictSelect($('#emp-gender'), 'gender', '0', null);
        });
        AquaMES.loadDict('employee_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'employee_status', '', '全部');
            AquaMES.fillDictSelect($('#emp-status'), 'employee_status', '0', null);
            loadOrgs();
            loadList(1);
        });

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-emp').on('click', openAdd);
        $('#btn-save-emp').on('click', saveEmp);
        $('#emp-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') { openEdit(id); }
            else if (act === 'del') { deleteEmp(id); }
        });
    });
})(jQuery);
