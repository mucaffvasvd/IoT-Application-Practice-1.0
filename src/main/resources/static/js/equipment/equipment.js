/* 设备台账页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null };

    function statusBadge(status) {
        var text = AquaMES.dictLabel('equipment_status', status) || ('状态' + status);
        var cls = 'secondary';
        if (status === 0) { cls = 'success'; }
        else if (status === 1) { cls = 'warning'; }
        else if (status === 2) { cls = 'info'; }
        else if (status === 3) { cls = 'secondary'; }
        else if (status === 4) { cls = 'danger'; }
        return '<span class="badge text-bg-' + cls + '">' + AquaMES.escapeHtml(text) + '</span>';
    }

    function loadStations(cb) {
        AquaMES.get('/api/base/org/options', {}, function (orgs) {
            var html = '<option value="">不指定安装位置</option>';
            $.each(orgs || [], function (i, o) {
                if (o.orgType !== 6 || o.status !== 0) { return; }
                var depth = o.ancestors ? Math.max(0, String(o.ancestors).split(',').length - 1) : 0;
                var prefix = new Array(depth + 1).join('　　');
                var label = prefix + (depth > 0 ? '└ ' : '') + o.orgName + '（' + o.orgCode + '）';
                html += '<option value="' + o.orgId + '">' + AquaMES.escapeHtml(label) + '</option>';
            });
            $('#equip-orgId').html(html);
            if (cb) { cb(); }
        });
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            equipmentCode: $('#q-equipmentCode').val().trim(),
            equipmentName: $('#q-equipmentName').val().trim(),
            equipmentType: $('#q-equipmentType').val(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/equipment/equipment/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="9" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无设备数据</td></tr>';
            } else {
                $.each(page.list, function (i, e) {
                    state.rows[e.equipmentId] = e;
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + e.equipmentId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + e.equipmentId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(e.equipmentCode) + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(e.equipmentName) + '</td>' +
                        '<td><span class="badge text-bg-light border">' + AquaMES.escapeHtml(e.equipmentType || '-') + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(e.spec || '-') + '</td>' +
                        '<td>' + (e.orgName
                            ? AquaMES.escapeHtml(e.orgName) + ' <span class="text-muted small">' + AquaMES.escapeHtml(e.orgCode || '') + '</span>'
                            : '<span class="text-muted">未指定</span>') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(e.purchaseDate || '-') + '</td>' +
                        '<td>' + statusBadge(e.status) + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(e.remark || '-') + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#equip-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#equip-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#equip-pager'), page, loadList);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#equip-form')[0].reset();
        $('#equip-equipmentId').val('');
        $('#equip-modal-title').text('新增设备');
        AquaMES.fillDictSelect($('#equip-status'), 'equipment_status', '0', null);
        loadStations();
        AquaMES.showModal('equip-modal');
    }

    function openEdit(equipmentId) {
        AquaMES.get('/api/equipment/equipment/' + equipmentId, {}, function (e) {
            state.editing = e;
            $('#equip-modal-title').text('修改设备 - ' + e.equipmentName);
            $('#equip-equipmentId').val(e.equipmentId);
            $('#equip-equipmentCode').val(e.equipmentCode || '');
            $('#equip-equipmentName').val(e.equipmentName || '');
            $('#equip-equipmentType').val(e.equipmentType || '');
            $('#equip-spec').val(e.spec || '');
            $('#equip-purchaseDate').val(e.purchaseDate || '');
            $('#equip-remark').val(e.remark || '');
            AquaMES.fillDictSelect($('#equip-status'), 'equipment_status', String(e.status === null || e.status === undefined ? 0 : e.status), null);
            loadStations(function () {
                $('#equip-orgId').val(e.orgId ? String(e.orgId) : '');
            });
            AquaMES.showModal('equip-modal');
        });
    }

    function saveEquip() {
        var isEdit = !!state.editing;
        var code = $('#equip-equipmentCode').val().trim();
        var name = $('#equip-equipmentName').val().trim();
        var type = $('#equip-equipmentType').val().trim();
        if (!code) { AquaMES.toast('请输入设备编码', 'warning'); return; }
        if (!name) { AquaMES.toast('请输入设备名称', 'warning'); return; }
        if (!type) { AquaMES.toast('请输入设备类型', 'warning'); return; }
        var orgId = $('#equip-orgId').val();
        var purchaseDate = $('#equip-purchaseDate').val();
        var dto = {
            equipmentId: isEdit ? state.editing.equipmentId : null,
            equipmentCode: code,
            equipmentName: name,
            equipmentType: type,
            spec: $('#equip-spec').val().trim(),
            orgId: orgId ? Number(orgId) : null,
            purchaseDate: purchaseDate || null,
            status: parseInt($('#equip-status').val(), 10),
            remark: $('#equip-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/equipment/equipment/edit' : '/api/equipment/equipment/add', dto, function () {
            AquaMES.hideModal('equip-modal');
            AquaMES.toast(isEdit ? '设备修改成功' : '设备新增成功', 'success');
            loadList();
        });
    }

    function deleteEquip(equipmentId) {
        var e = state.rows[equipmentId];
        if (!e) { return; }
        AquaMES.confirmAction('确定删除设备“' + e.equipmentName + '（' + e.equipmentCode + '）”吗？存在保养/故障/采集记录时不能删除。', function () {
            AquaMES.postForm('/api/equipment/equipment/delete', { equipmentId: equipmentId }, function () {
                AquaMES.toast('设备已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('equipment_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'equipment_status', '', '全部');
            loadList(1);
        });
        loadStations();

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-equip').on('click', openAdd);
        $('#btn-save-equip').on('click', saveEquip);
        $('#equip-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') { openEdit(id); }
            else if (act === 'del') { deleteEquip(id); }
        });
    });
})(jQuery);
