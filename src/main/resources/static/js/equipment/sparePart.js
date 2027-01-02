/* 备件基础资料页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null };

    function esc(v) {
        return AquaMES.escapeHtml(v === null || v === undefined || v === '' ? '-' : v);
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            materialCode: $('#q-code').val().trim(),
            materialName: $('#q-name').val().trim(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/equipment/spare-part/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="8" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无备件资料</td></tr>';
            } else {
                $.each(page.list, function (i, m) {
                    state.rows[m.materialId] = m;
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + m.materialId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + m.materialId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + esc(m.materialCode) + '</span></td>' +
                        '<td class="fw-semibold">' + esc(m.materialName) + '</td>' +
                        '<td>' + esc(m.spec) + '</td>' +
                        '<td>' + esc(m.unit) + '</td>' +
                        '<td>' + esc(m.safetyStock) + '</td>' +
                        '<td><span class="badge ' + (m.status === 1 ? 'text-bg-success' : 'text-bg-secondary') + '">'
                        + (m.status === 1 ? '启用' : '停用') + '</span></td>' +
                        '<td class="small text-muted">' + esc(m.remark) + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#spare-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#spare-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#spare-pager'), page, loadList);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#spare-form')[0].reset();
        $('#spare-materialId').val('');
        $('#spare-unit').val('件');
        $('#spare-safetyStock').val('0');
        $('#spare-status').val('1');
        $('#spare-modal-title').text('新增备件');
        AquaMES.showModal('spare-modal');
    }

    function openEdit(id) {
        var m = state.rows[id];
        if (!m) { return; }
        state.editing = m;
        $('#spare-modal-title').text('修改备件 - ' + m.materialName);
        $('#spare-materialId').val(m.materialId);
        $('#spare-code').val(m.materialCode || '');
        $('#spare-name').val(m.materialName || '');
        $('#spare-spec').val(m.spec || '');
        $('#spare-unit').val(m.unit || '件');
        $('#spare-safetyStock').val(m.safetyStock === null || m.safetyStock === undefined ? '0' : m.safetyStock);
        $('#spare-status').val(m.status === 0 ? '0' : '1');
        $('#spare-remark').val(m.remark || '');
        AquaMES.showModal('spare-modal');
    }

    function save() {
        var isEdit = !!state.editing;
        var code = $('#spare-code').val().trim();
        var name = $('#spare-name').val().trim();
        var unit = $('#spare-unit').val().trim();
        var stockText = $('#spare-safetyStock').val();
        if (!code) { AquaMES.toast('请输入备件编码', 'warning'); return; }
        if (!name) { AquaMES.toast('请输入备件名称', 'warning'); return; }
        if (!unit) { AquaMES.toast('请输入计量单位', 'warning'); return; }
        if (stockText !== '' && Number(stockText) < 0) { AquaMES.toast('安全库存不能为负数', 'warning'); return; }
        var dto = {
            materialId: isEdit ? state.editing.materialId : null,
            materialCode: code,
            materialName: name,
            materialType: 5,
            spec: $('#spare-spec').val().trim(),
            unit: unit,
            safetyStock: stockText === '' ? 0 : Number(stockText),
            status: parseInt($('#spare-status').val(), 10),
            remark: $('#spare-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/equipment/spare-part/edit' : '/api/equipment/spare-part/add', dto, function () {
            AquaMES.hideModal('spare-modal');
            AquaMES.toast(isEdit ? '备件修改成功' : '备件新增成功', 'success');
            loadList(isEdit ? state.pageNum : 1);
        });
    }

    function remove(id) {
        var m = state.rows[id];
        if (!m) { return; }
        AquaMES.confirmAction('确定删除备件“' + m.materialName + '”吗？已被业务引用的备件不能删除。', function () {
            AquaMES.postJson('/api/equipment/spare-part/delete', { materialId: id }, function () {
                AquaMES.toast('备件已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        loadList(1);
        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#btn-add-spare').on('click', openAdd);
        $('#btn-save-spare').on('click', save);
        $('#spare-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') { openEdit(id); }
            else if (act === 'del') { remove(id); }
        });
    });
})(jQuery);
