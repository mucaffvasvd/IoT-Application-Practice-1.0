/* 物料产品页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null };

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            materialCode: $('#q-materialCode').val().trim(),
            materialName: $('#q-materialName').val().trim(),
            materialType: $('#q-materialType').val(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/base/material/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="10" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无物料数据</td></tr>';
            } else {
                $.each(page.list, function (i, m) {
                    state.rows[m.materialId] = m;
                    var typeName = AquaMES.dictLabel('material_type', m.materialType);
                    var statusBadge = m.status === 1
                        ? '<span class="badge text-bg-success">启用</span>'
                        : '<span class="badge text-bg-danger">停用</span>';
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + m.materialId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + m.materialId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(m.materialCode) + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(m.materialName) + '</td>' +
                        '<td><span class="badge text-bg-light border">' + AquaMES.escapeHtml(typeName) + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(m.spec || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(m.unit || '-') + '</td>' +
                        '<td>' + (m.shelfLifeDays === null || m.shelfLifeDays === undefined ? '-' : m.shelfLifeDays) + '</td>' +
                        '<td>' + (m.safetyStock === null || m.safetyStock === undefined ? '-' : Number(m.safetyStock)) + '</td>' +
                        '<td>' + statusBadge + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(m.remark || '-') + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#mat-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#mat-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#mat-pager'), page, loadList);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#mat-form')[0].reset();
        $('#mat-materialId').val('');
        $('#mat-modal-title').text('新增物料');
        AquaMES.fillDictSelect($('#mat-materialType'), 'material_type', '3', null);
        $('#mat-status').val('1');
        $('#mat-safetyStock').val('0');
        AquaMES.showModal('mat-modal');
    }

    function openEdit(materialId) {
        AquaMES.get('/api/base/material/' + materialId, {}, function (m) {
            state.editing = m;
            $('#mat-modal-title').text('修改物料 - ' + m.materialName);
            $('#mat-materialId').val(m.materialId);
            $('#mat-materialCode').val(m.materialCode || '');
            $('#mat-materialName').val(m.materialName || '');
            AquaMES.fillDictSelect($('#mat-materialType'), 'material_type', String(m.materialType), null);
            $('#mat-spec').val(m.spec || '');
            $('#mat-unit').val(m.unit || '');
            $('#mat-shelfLifeDays').val(m.shelfLifeDays === null || m.shelfLifeDays === undefined ? '' : m.shelfLifeDays);
            $('#mat-safetyStock').val(m.safetyStock === null || m.safetyStock === undefined ? '0' : Number(m.safetyStock));
            $('#mat-status').val(String(m.status === null || m.status === undefined ? 1 : m.status));
            $('#mat-remark').val(m.remark || '');
            AquaMES.showModal('mat-modal');
        });
    }

    function saveMat() {
        var isEdit = !!state.editing;
        var code = $('#mat-materialCode').val().trim();
        var name = $('#mat-materialName').val().trim();
        var type = $('#mat-materialType').val();
        var unit = $('#mat-unit').val().trim();
        if (!code) { AquaMES.toast('请输入物料编码', 'warning'); return; }
        if (!name) { AquaMES.toast('请输入物料名称', 'warning'); return; }
        if (!type) { AquaMES.toast('请选择物料类型', 'warning'); return; }
        if (!unit) { AquaMES.toast('请输入计量单位', 'warning'); return; }
        var shelf = $('#mat-shelfLifeDays').val();
        var safety = $('#mat-safetyStock').val();
        var dto = {
            materialId: isEdit ? state.editing.materialId : null,
            materialCode: code,
            materialName: name,
            materialType: parseInt(type, 10),
            spec: $('#mat-spec').val().trim(),
            unit: unit,
            shelfLifeDays: shelf === '' ? null : parseInt(shelf, 10),
            safetyStock: safety === '' ? 0 : Number(safety),
            status: parseInt($('#mat-status').val(), 10),
            remark: $('#mat-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/base/material/edit' : '/api/base/material/add', dto, function () {
            AquaMES.hideModal('mat-modal');
            AquaMES.toast(isEdit ? '物料修改成功' : '物料新增成功', 'success');
            loadList();
        });
    }

    function deleteMat(materialId) {
        var m = state.rows[materialId];
        if (!m) { return; }
        AquaMES.confirmAction('确定删除物料“' + m.materialName + '（' + m.materialCode + '）”吗？被 BOM/库存引用时不能删除。', function () {
            AquaMES.postForm('/api/base/material/delete', { materialId: materialId }, function () {
                AquaMES.toast('物料已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('material_type', function () {
            AquaMES.fillDictSelect($('#q-materialType'), 'material_type', '', '全部');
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
        $('#btn-add-mat').on('click', openAdd);
        $('#btn-save-mat').on('click', saveMat);
        $('#mat-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') { openEdit(id); }
            else if (act === 'del') { deleteMat(id); }
        });
    });
})(jQuery);
