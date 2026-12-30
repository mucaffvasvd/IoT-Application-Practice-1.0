/* 工艺路线页面脚本 */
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
        var text = AquaMES.dictLabel('route_status', status) || ('状态' + status);
        var cls = 'text-bg-warning';
        if (status === 0) { cls = 'text-bg-secondary'; }
        else if (status === 1) { cls = 'text-bg-success'; }
        else if (status === 2) { cls = 'text-bg-dark'; }
        return '<span class="badge ' + cls + '">' + AquaMES.escapeHtml(text) + '</span>';
    }

    function params() {
        return {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            routeCode: $('#q-routeCode').val().trim(),
            routeName: $('#q-routeName').val().trim(),
            productName: $('#q-productName').val().trim(),
            status: $('#q-status').val()
        };
    }

    function loadList(pageNum) {
        if (pageNum) { state.pageNum = pageNum; }
        AquaMES.get('/api/process/route/page', params(), function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="9" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无工艺路线数据</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.routeId] = r;
                    var opHtml = '<button class="btn btn-outline-secondary btn-sm me-1" data-act="processes" data-id="' + r.routeId + '">工序</button>';
                    if (window.AQ_PERMS.edit && r.status !== 1) {
                        opHtml += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + r.routeId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.enable) {
                        if (r.status !== 1) {
                            opHtml += '<button class="btn btn-outline-success btn-sm me-1" data-act="enable" data-id="' + r.routeId + '">启用</button>';
                        } else {
                            opHtml += '<button class="btn btn-outline-warning btn-sm me-1" data-act="disable" data-id="' + r.routeId + '">停用</button>';
                        }
                    }
                    if (window.AQ_PERMS.del && r.status !== 1) {
                        opHtml += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + r.routeId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(r.routeCode) + '</span></td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(r.routeName) + '</td>' +
                        '<td>' + (r.productCode ? '<span class="aq-code">' + AquaMES.escapeHtml(r.productCode) + '</span> ' : '') + AquaMES.escapeHtml(r.productName || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(r.version || '-') + '</td>' +
                        '<td>' + (r.processCount === null || r.processCount === undefined ? 0 : r.processCount) + '</td>' +
                        '<td>' + (r.totalHours === null || r.totalHours === undefined ? '0.00' : Number(r.totalHours).toFixed(2)) + '</td>' +
                        '<td>' + statusBadge(r.status) + '</td>' +
                        '<td class="text-muted small">' + AquaMES.escapeHtml(r.remark || '-') + '</td>' +
                        '<td class="text-end aq-actions">' + opHtml + '</td>' +
                        '</tr>';
                });
            }
            $('#route-tbody').html(html);
            var totalPages = Math.max(1, Math.ceil((page.total || 0) / (page.pageSize || 10)));
            $('#route-total').text('共 ' + (page.total || 0) + ' 条，第 ' + (page.pageNum || 1) + ' / ' + totalPages + ' 页');
            AquaMES.renderPagination($('#route-pager'), page, loadList);
        });
    }

    function fillProductSelect(selectedId) {
        var html = '<option value="">请选择成品</option>';
        var target = selectedId ? String(selectedId) : '';
        var found = false;
        $.each(state.products, function (i, m) {
            var label = m.materialCode + ' - ' + m.materialName + (m.status === 1 ? '' : ' [停用]');
            if (String(m.materialId) === target) { found = true; }
            html += '<option value="' + m.materialId + '"' + (String(m.materialId) === target ? ' selected' : '') + '>'
                + AquaMES.escapeHtml(label) + '</option>';
        });
        if (!found && selectedId) {
            html += '<option value="' + selectedId + '" selected>产品ID ' + selectedId + '</option>';
        }
        $('#route-productId').html(html);
    }

    function openAdd() {
        state.editing = null;
        loadMaterialOptions(function () {
            $('#route-form')[0].reset();
            $('#route-routeId').val('');
            $('#route-modal-title').text('新增工艺路线');
            fillProductSelect(null);
            $('#route-version').val('V1.0');
            AquaMES.showModal('route-modal');
        });
    }

    function openEdit(routeId) {
        loadMaterialOptions(function () {
            AquaMES.get('/api/process/route/' + routeId, {}, function (r) {
                state.editing = r;
                $('#route-modal-title').text('修改工艺路线 - ' + r.routeCode);
                $('#route-routeId').val(r.routeId);
                $('#route-routeCode').val(r.routeCode || '');
                $('#route-routeName').val(r.routeName || '');
                fillProductSelect(r.productId);
                $('#route-version').val(r.version || 'V1.0');
                $('#route-remark').val(r.remark || '');
                AquaMES.showModal('route-modal');
            });
        });
    }

    function saveRoute() {
        var isEdit = !!state.editing;
        var routeCode = $('#route-routeCode').val().trim();
        var routeName = $('#route-routeName').val().trim();
        var productId = $('#route-productId').val();
        var version = $('#route-version').val().trim();
        if (!routeCode) { AquaMES.toast('请输入路线编码', 'warning'); return; }
        if (!routeName) { AquaMES.toast('请输入路线名称', 'warning'); return; }
        if (!productId) { AquaMES.toast('请选择产品', 'warning'); return; }
        if (!version) { AquaMES.toast('请输入版本号', 'warning'); return; }
        var dto = {
            routeId: isEdit ? state.editing.routeId : null,
            routeCode: routeCode,
            routeName: routeName,
            productId: Number(productId),
            version: version,
            remark: $('#route-remark').val().trim()
        };
        AquaMES.postJson(isEdit ? '/api/process/route/edit' : '/api/process/route/add', dto, function () {
            AquaMES.hideModal('route-modal');
            AquaMES.toast(isEdit ? '工艺路线修改成功' : '工艺路线新增成功（草稿状态）', 'success');
            loadList();
        });
    }

    function changeStatus(routeId, status) {
        var r = state.rows[routeId];
        if (!r) { return; }
        var tip = status === 1
            ? '确定启用工艺路线“' + r.routeCode + '”吗？启用需至少配置一道工序，且同一产品其他启用版本的路线将自动停用。'
            : '确定停用工艺路线“' + r.routeCode + '”吗？停用后该产品暂无启用路线。';
        AquaMES.confirmAction(tip, function () {
            AquaMES.postForm('/api/process/route/changeStatus', { routeId: routeId, status: status }, function () {
                AquaMES.toast(status === 1 ? '工艺路线已启用' : '工艺路线已停用', 'success');
                loadList();
            });
        });
    }

    function deleteRoute(routeId) {
        var r = state.rows[routeId];
        if (!r) { return; }
        AquaMES.confirmAction('确定删除工艺路线“' + r.routeCode + '”吗？其路线工序配置将一并删除且不可恢复；被生产工单引用时不能删除。', function () {
            AquaMES.postForm('/api/process/route/delete', { routeId: routeId }, function () {
                AquaMES.toast('工艺路线已删除', 'success');
                loadList();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('route_status', function () {
            AquaMES.fillDictSelect($('#q-status'), 'route_status', '', '全部');
            loadList(1);
        });
        loadMaterialOptions();

        $('#btn-search').on('click', function () { loadList(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadList(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadList(1); }
        });
        $('#btn-add-route').on('click', openAdd);
        $('#btn-save-route').on('click', saveRoute);
        $('#route-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'processes') {
                window.location.href = '/process/route-process?routeId=' + id;
            } else if (act === 'edit') {
                openEdit(id);
            } else if (act === 'enable') {
                changeStatus(id, 1);
            } else if (act === 'disable') {
                changeStatus(id, 2);
            } else if (act === 'del') {
                deleteRoute(id);
            }
        });
    });
})(jQuery);