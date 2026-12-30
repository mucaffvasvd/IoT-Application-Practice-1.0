/* BOM 管理页面脚本 */
(function ($) {
    'use strict';

    var state = { pageNum: 1, pageSize: 10, rows: {}, editing: null, materials: [], products: [] };

    function loadMaterialOptions(cb) {
        AquaMES.get('/api/base/material/options', {}, function (list) {
            state.materials = list || [];
            state.products = $.grep(state.materials, function (m) { return m.materialType === 1; });
            if (cb) { cb(); }
        });
    }

    function statusBadge(status) {
        if (status === 1) {
            return '<span class="badge text-bg-success">启用</span>';
        }
        if (status === 2) {
            return '<span class="badge text-bg-secondary">停用</span>';
        }
        return '<span class="badge text-bg-warning">草稿</span>';
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            bomCode: $('#q-bomCode').val().trim(),
            bomName: $('#q-bomName').val().trim(),
            productName: $('#q-productName').val().trim(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/base/bom/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="9" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无 BOM 数据</td></tr>';
            } else {
                $.each(page.list, function (i, b) {
                    state.rows[b.bomId] = b;
                    var ops = '<button class="btn btn-outline-secondary btn-sm me-1" data-act="view" data-id="' + b.bomId + '">查看</button>';
                    if (window.AQ_PERMS.edit && b.status !== 1) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + b.bomId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.enable) {
                        if (b.status !== 1) {
                            ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="enable" data-id="' + b.bomId + '">启用</button>';
                        } else {
                            ops += '<button class="btn btn-outline-warning btn-sm me-1" data-act="disable" data-id="' + b.bomId + '">停用</button>';
                        }
                    }
                    if (window.AQ_PERMS.del && b.status !== 1) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + b.bomId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(b.bomCode) + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(b.bomName) + '</td>' +
                        '<td>' + (b.productCode ? '<span class="aq-code">' + AquaMES.escapeHtml(b.productCode) + '</span> ' : '') + AquaMES.escapeHtml(b.productName || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.version || '-') + '</td>' +
                        '<td>' + statusBadge(b.status) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(b.effectiveDate || '-') + '</td>' +
                        '<td>' + (b.itemCount === null || b.itemCount === undefined ? 0 : b.itemCount) + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(b.remark || '-') + '</td>' +
                        '<td class="text-end aq-actions">' + ops + '</td>' +
                        '</tr>';
                });
            }
            $('#bom-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#bom-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#bom-pager'), page, loadList);
        });
    }

    function materialSelectHtml(selectedId) {
        var html = '<option value="">请选择物料</option>';
        var target = selectedId ? String(selectedId) : '';
        $.each(state.materials, function (i, m) {
            if (m.status !== 1) { return; }
            var label = m.materialCode + ' - ' + m.materialName + (m.spec ? '（' + m.spec + '）' : '') + ' / ' + m.unit;
            html += '<option value="' + m.materialId + '"' + (String(m.materialId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(label) + '</option>';
        });
        return html;
    }

    function addItemRow(item) {
        item = item || {};
        var seq = item.seqNo || ($('#bom-items-tbody tr').length + 1);
        var html = '<tr class="bom-item-row">' +
            '<td><select class="form-select form-select-sm bom-item-material">' + materialSelectHtml(item.materialId) + '</select></td>' +
            '<td><input type="number" class="form-control form-control-sm bom-item-qty" min="0.0001" step="0.0001" value="' + (item.qtyPer !== undefined && item.qtyPer !== null ? item.qtyPer : '') + '" placeholder=">0"></td>' +
            '<td><input type="number" class="form-control form-control-sm bom-item-loss" min="0" max="100" step="0.01" value="' + (item.lossRate !== undefined && item.lossRate !== null ? item.lossRate : 0) + '"></td>' +
            '<td><input type="number" class="form-control form-control-sm bom-item-seq" min="1" step="1" value="' + seq + '"></td>' +
            '<td><input type="text" class="form-control form-control-sm bom-item-remark" maxlength="500" value="' + AquaMES.escapeHtml(item.remark || '') + '"></td>' +
            '<td class="text-end"><button type="button" class="btn btn-outline-danger btn-sm btn-remove-item"><i class="bi bi-trash"></i></button></td>' +
            '</tr>';
        $('#bom-items-tbody').append(html);
    }

    function fillProductSelect(selectedId) {
        var html = '<option value="">请选择产品</option>';
        var target = selectedId ? String(selectedId) : '';
        var found = false;
        $.each(state.products, function (i, m) {
            var label = m.materialCode + ' - ' + m.materialName + (m.status === 1 ? '' : ' [停用]');
            if (String(m.materialId) === target) { found = true; }
            html += '<option value="' + m.materialId + '"' + (String(m.materialId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(label) + '</option>';
        });
        if (!found && selectedId) {
            var row = state.rows && state.rows;
            html += '<option value="' + selectedId + '" selected>产品ID ' + selectedId + '</option>';
        }
        $('#bom-productId').html(html);
    }

    function openAdd() {
        state.editing = null;
        loadMaterialOptions(function () {
            $('#bom-form')[0].reset();
            $('#bom-bomId').val('');
            $('#bom-modal-title').text('新增 BOM');
            fillProductSelect(null);
            $('#bom-version').val('V1.0');
            $('#bom-effectiveDate').val('');
            $('#bom-items-tbody').empty();
            addItemRow({ seqNo: 1, lossRate: 0 });
            AquaMES.showModal('bom-modal');
        });
    }

    function openEdit(bomId) {
        loadMaterialOptions(function () {
            AquaMES.get('/api/base/bom/' + bomId, {}, function (b) {
                state.editing = b;
                $('#bom-modal-title').text('修改 BOM - ' + b.bomCode);
                $('#bom-bomId').val(b.bomId);
                $('#bom-bomCode').val(b.bomCode || '');
                $('#bom-bomName').val(b.bomName || '');
                fillProductSelect(b.productId);
                $('#bom-version').val(b.version || 'V1.0');
                $('#bom-effectiveDate').val(b.effectiveDate || '');
                $('#bom-remark').val(b.remark || '');
                $('#bom-items-tbody').empty();
                $.each(b.items || [], function (i, it) { addItemRow(it); });
                if (!b.items || b.items.length === 0) { addItemRow({ seqNo: 1, lossRate: 0 }); }
                AquaMES.showModal('bom-modal');
            });
        });
    }

    function saveBom() {
        var isEdit = !!state.editing;
        var bomCode = $('#bom-bomCode').val().trim();
        var bomName = $('#bom-bomName').val().trim();
        var productId = $('#bom-productId').val();
        var version = $('#bom-version').val().trim();
        if (!bomCode) { AquaMES.toast('请输入 BOM 编码', 'warning'); return; }
        if (!bomName) { AquaMES.toast('请输入 BOM 名称', 'warning'); return; }
        if (!productId) { AquaMES.toast('请选择产品', 'warning'); return; }
        if (!version) { AquaMES.toast('请输入版本号', 'warning'); return; }

        var items = [];
        var seen = {};
        var valid = true;
        $('#bom-items-tbody tr.bom-item-row').each(function (idx) {
            var $tr = $(this);
            var materialId = $tr.find('.bom-item-material').val();
            var qtyText = $tr.find('.bom-item-qty').val();
            var lossText = $tr.find('.bom-item-loss').val();
            var seqText = $tr.find('.bom-item-seq').val();
            var remark = $tr.find('.bom-item-remark').val().trim();
            if (!materialId) {
                AquaMES.toast('第 ' + (idx + 1) + ' 行请选择物料', 'warning');
                valid = false; return false;
            }
            if (String(materialId) === String(productId)) {
                AquaMES.toast('第 ' + (idx + 1) + ' 行明细物料不能是产品自身', 'warning');
                valid = false; return false;
            }
            if (seen[materialId]) {
                AquaMES.toast('第 ' + (idx + 1) + ' 行物料重复', 'warning');
                valid = false; return false;
            }
            seen[materialId] = true;
            var qty = Number(qtyText);
            if (!qtyText || isNaN(qty) || qty <= 0) {
                AquaMES.toast('第 ' + (idx + 1) + ' 行单位用量必须大于 0', 'warning');
                valid = false; return false;
            }
            var loss = lossText === '' ? 0 : Number(lossText);
            if (isNaN(loss) || loss < 0 || loss > 100) {
                AquaMES.toast('第 ' + (idx + 1) + ' 行损耗率必须在 0~100 之间', 'warning');
                valid = false; return false;
            }
            var seq = seqText === '' ? (idx + 1) : parseInt(seqText, 10);
            if (isNaN(seq) || seq < 1) {
                AquaMES.toast('第 ' + (idx + 1) + ' 行投料顺序必须大于等于 1', 'warning');
                valid = false; return false;
            }
            items.push({
                materialId: Number(materialId),
                qtyPer: qty,
                lossRate: loss,
                seqNo: seq,
                remark: remark
            });
        });
        if (!valid) { return; }
        if (items.length === 0) { AquaMES.toast('BOM 明细至少需要一行', 'warning'); return; }

        var effectiveDate = $('#bom-effectiveDate').val();
        var dto = {
            bomId: isEdit ? state.editing.bomId : null,
            bomCode: bomCode,
            bomName: bomName,
            productId: Number(productId),
            version: version,
            effectiveDate: effectiveDate || null,
            remark: $('#bom-remark').val().trim(),
            items: items
        };
        AquaMES.postJson(isEdit ? '/api/base/bom/edit' : '/api/base/bom/add', dto, function () {
            AquaMES.hideModal('bom-modal');
            AquaMES.toast(isEdit ? 'BOM 修改成功' : 'BOM 新增成功（草稿状态）', 'success');
            loadList();
        });
    }

    function viewBom(bomId) {
        AquaMES.get('/api/base/bom/' + bomId, {}, function (b) {
            $('#bom-view-title').text('BOM 详情 - ' + b.bomCode);
            $('#bom-view-head').html(
                '<div class="col-md-4"><span class="text-muted">BOM 名称：</span>' + AquaMES.escapeHtml(b.bomName) + '</div>' +
                '<div class="col-md-4"><span class="text-muted">产品：</span>' + AquaMES.escapeHtml((b.productCode || '') + ' ' + (b.productName || '')) + '</div>' +
                '<div class="col-md-4"><span class="text-muted">版本：</span>' + AquaMES.escapeHtml(b.version || '-') + '</div>' +
                '<div class="col-md-4"><span class="text-muted">状态：</span>' + statusBadge(b.status) + '</div>' +
                '<div class="col-md-4"><span class="text-muted">生效日期：</span>' + AquaMES.escapeHtml(b.effectiveDate || '-') + '</div>' +
                '<div class="col-md-4"><span class="text-muted">明细数：</span>' + ((b.items || []).length) + '</div>' +
                (b.remark ? '<div class="col-12"><span class="text-muted">备注：</span>' + AquaMES.escapeHtml(b.remark) + '</div>' : '')
            );
            var html = '';
            if (!b.items || b.items.length === 0) {
                html = '<tr><td colspan="8" class="aq-empty">暂无明细</td></tr>';
            } else {
                $.each(b.items, function (i, it) {
                    html += '<tr>' +
                        '<td>' + (it.seqNo === null || it.seqNo === undefined ? '' : it.seqNo) + '</td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(it.materialCode || '') + '</span></td>' +
                        '<td>' + AquaMES.escapeHtml(it.materialName || '') + (it.materialSpec ? ' <span class="text-muted small">' + AquaMES.escapeHtml(it.materialSpec) + '</span>' : '') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(AquaMES.dictLabel('material_type', it.materialType) || '-') + '</td>' +
                        '<td>' + (it.qtyPer === null || it.qtyPer === undefined ? '' : Number(it.qtyPer)) + '</td>' +
                        '<td>' + (it.lossRate === null || it.lossRate === undefined ? '0' : Number(it.lossRate)) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(it.materialUnit || '') + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(it.remark || '-') + '</td>' +
                        '</tr>';
                });
            }
            $('#bom-view-items').html(html);
            AquaMES.showModal('bom-view-modal');
        });
    }

    function changeStatus(bomId, status) {
        var b = state.rows[bomId];
        if (!b) { return; }
        var tip = status === 1
            ? '确定启用 BOM“' + b.bomCode + '”吗？启用需至少一条明细，且同一产品其他启用版本的 BOM 将自动停用。'
            : '确定停用 BOM“' + b.bomCode + '”吗？停用后该产品暂无启用 BOM。';
        AquaMES.confirmAction(tip, function () {
            AquaMES.postForm('/api/base/bom/changeStatus', { bomId: bomId, status: status }, function () {
                AquaMES.toast(status === 1 ? 'BOM 已启用' : 'BOM 已停用', 'success');
                loadList();
            });
        });
    }

    function deleteBom(bomId) {
        var b = state.rows[bomId];
        if (!b) { return; }
        AquaMES.confirmAction('确定删除 BOM“' + b.bomCode + '”吗？删除后明细一并删除且不可恢复。', function () {
            AquaMES.postForm('/api/base/bom/delete', { bomId: bomId }, function () {
                AquaMES.toast('BOM 已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('bom_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'bom_status', '', '全部');
            loadList(1);
        });
        AquaMES.loadDict('material_type', function () { /* 详情页显示物料类型 */ });
        loadMaterialOptions();

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-bom').on('click', openAdd);
        $('#btn-save-bom').on('click', saveBom);
        $('#btn-add-item').on('click', function () { addItemRow(null); });
        $('#bom-items-tbody').on('click', '.btn-remove-item', function () {
            if ($('#bom-items-tbody tr.bom-item-row').length <= 1) {
                AquaMES.toast('至少保留一行明细', 'warning');
                return;
            }
            $(this).closest('tr').remove();
        });
        $('#bom-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'view') { viewBom(id); }
            else if (act === 'edit') { openEdit(id); }
            else if (act === 'enable') { changeStatus(id, 1); }
            else if (act === 'disable') { changeStatus(id, 2); }
            else if (act === 'del') { deleteBom(id); }
        });
    });
})(jQuery);
