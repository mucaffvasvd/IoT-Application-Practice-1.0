/* 组织资源页面脚本 */
(function ($) {
    'use strict';

    var state = { rows: {}, options: [], byId: {}, editing: null, loaded: false };

    function loadOptions(cb) {
        AquaMES.get('/api/base/org/options', {}, function (list) {
            state.options = list || [];
            state.byId = {};
            $.each(state.options, function (i, o) { state.byId[o.orgId] = o; });
            state.loaded = true;
            if (cb) { cb(); }
        });
    }

    function params() {
        return {
            orgName: $('#q-orgName').val().trim(),
            orgCode: $('#q-orgCode').val().trim(),
            orgType: $('#q-orgType').val(),
            status: $('#q-status').val()
        };
    }

    function flatten(nodes, depth, out) {
        $.each(nodes || [], function (i, n) {
            out.push({ node: n, depth: depth });
            flatten(n.children, depth + 1, out);
        });
    }

    function loadTree() {
        AquaMES.get('/api/base/org/tree', params(), function (tree) {
            var rows = [];
            flatten(tree || [], 0, rows);
            state.rows = {};
            var html = '';
            if (rows.length === 0) {
                html = '<tr><td colspan="8" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无组织数据</td></tr>';
            } else {
                $.each(rows, function (i, item) {
                    var o = item.node;
                    state.rows[o.orgId] = o;
                    var indent = item.depth * 22 + 6;
                    var icon = item.depth === 0 ? 'bi-building' : (o.orgType === 6 ? 'bi-geo-alt' : 'bi-diagram-2');
                    var typeName = AquaMES.dictLabel('org_type', o.orgType) || ('类型' + o.orgType);
                    var statusBadge = o.status === 0
                        ? '<span class="badge text-bg-success">正常</span>'
                        : '<span class="badge text-bg-danger">停用</span>';
                    var ops = '';
                    if (window.AQ_PERMS.add && o.orgType < 6) {
                        ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="child" data-id="' + o.orgId + '">新增下级</button>';
                    }
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + o.orgId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + o.orgId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td><div style="padding-left:' + indent + 'px" class="d-flex align-items-center gap-1">' +
                        (item.depth > 0 ? '<i class="bi bi-arrow-return-right text-muted"></i>' : '') +
                        '<i class="bi ' + icon + ' text-primary"></i>' +
                        '<span class="fw-semibold">' + AquaMES.escapeHtml(o.orgName) + '</span></div></td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(o.orgCode) + '</span></td>' +
                        '<td><span class="badge text-bg-light border">' + AquaMES.escapeHtml(typeName) + '</span></td>' +
                        '<td>' + (o.orderNum === null || o.orderNum === undefined ? '' : o.orderNum) + '</td>' +
                        '<td>' + AquaMES.escapeHtml(o.leader || '-') + '</td>' +
                        '<td>' + AquaMES.escapeHtml(o.phone || '-') + '</td>' +
                        '<td>' + statusBadge + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#org-tbody').html(html);
            $('#org-total').text('共 ' + rows.length + ' 个组织节点');
        });
    }

    function buildParentOptions(excludeId) {
        var html = '<option value="0">无（作为根节点 / 企业）</option>';
        $.each(state.options, function (i, o) {
            if (o.orgType >= 6) {
                return;
            }
            if (excludeId && (o.orgId === excludeId || (o.ancestors && (',' + o.ancestors + ',').indexOf(',' + excludeId + ',') >= 0))) {
                return;
            }
            var depth = o.ancestors ? Math.max(0, String(o.ancestors).split(',').length - 1) : 0;
            var prefix = new Array(depth + 1).join('　　');
            var typeName = AquaMES.dictLabel('org_type', o.orgType);
            var label = prefix + (depth > 0 ? '└ ' : '') + o.orgName + '（' + typeName + '）';
            html += '<option value="' + o.orgId + '">' + AquaMES.escapeHtml(label) + '</option>';
        });
        $('#org-parentId').html(html);
    }

    function syncTypeByParent() {
        var parentId = Number($('#org-parentId').val() || 0);
        var type;
        if (!parentId) {
            type = 1;
        } else {
            var parent = state.byId[parentId];
            if (!parent) {
                type = '';
            } else {
                type = parent.orgType + 1;
            }
        }
        var label = type ? AquaMES.dictLabel('org_type', type) : '';
        $('#org-orgType').html(type ? '<option value="' + type + '">' + AquaMES.escapeHtml(label) + '</option>' : '<option value="">请选择上级</option>');
    }

    function openAdd(parentId) {
        state.editing = null;
        $('#org-form')[0].reset();
        $('#org-orgId').val('');
        $('#org-modal-title').text('新增组织');
        $('#org-orderNum').val('0');
        $('#org-status').val('0');
        loadOptions(function () {
            buildParentOptions(null);
            $('#org-parentId').val(String(parentId || 0));
            syncTypeByParent();
            AquaMES.showModal('org-modal');
        });
    }

    function openEdit(orgId) {
        AquaMES.get('/api/base/org/' + orgId, {}, function (o) {
            state.editing = o;
            $('#org-modal-title').text('修改组织 - ' + o.orgName);
            loadOptions(function () {
                buildParentOptions(o.orgId);
                $('#org-parentId').val(String(o.parentId || 0));
                syncTypeByParent();
                $('#org-orgCode').val(o.orgCode || '');
                $('#org-orgName').val(o.orgName || '');
                $('#org-orderNum').val(o.orderNum === null || o.orderNum === undefined ? 0 : o.orderNum);
                $('#org-leader').val(o.leader || '');
                $('#org-phone').val(o.phone || '');
                $('#org-status').val(String(o.status === null || o.status === undefined ? 0 : o.status));
                AquaMES.showModal('org-modal');
            });
        });
    }

    function saveOrg() {
        var isEdit = !!state.editing;
        var orgCode = $('#org-orgCode').val().trim();
        var orgName = $('#org-orgName').val().trim();
        var orgType = $('#org-orgType').val();
        if (!orgCode) {
            AquaMES.toast('请输入组织编码', 'warning');
            return;
        }
        if (!orgName) {
            AquaMES.toast('请输入组织名称', 'warning');
            return;
        }
        if (!orgType) {
            AquaMES.toast('组织类型不能为空', 'warning');
            return;
        }
        var dto = {
            orgId: isEdit ? state.editing.orgId : null,
            parentId: Number($('#org-parentId').val() || 0),
            orgCode: orgCode,
            orgName: orgName,
            orgType: Number(orgType),
            orderNum: parseInt($('#org-orderNum').val(), 10) || 0,
            leader: $('#org-leader').val().trim(),
            phone: $('#org-phone').val().trim(),
            status: parseInt($('#org-status').val(), 10)
        };
        AquaMES.postJson(isEdit ? '/api/base/org/edit' : '/api/base/org/add', dto, function () {
            AquaMES.hideModal('org-modal');
            AquaMES.toast(isEdit ? '组织修改成功' : '组织新增成功', 'success');
            loadOptions();
            loadTree();
        });
    }

    function deleteOrg(orgId) {
        var o = state.rows[orgId];
        if (!o) { return; }
        AquaMES.confirmAction('确定删除组织“' + o.orgName + '”吗？存在下级或引用时不能删除。', function () {
            AquaMES.postForm('/api/base/org/delete', { orgId: orgId }, function () {
                AquaMES.toast('组织已删除', 'success');
                loadOptions();
                loadTree();
            });
        });
    }

    $(function () {
        AquaMES.loadDict('org_type', function () {
            AquaMES.fillDictSelect($('#q-orgType'), 'org_type', '', '全部');
            loadOptions();
            loadTree();
        });

        $('#btn-search').on('click', loadTree);
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadTree();
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') { e.preventDefault(); loadTree(); }
        });
        $('#btn-add-org').on('click', function () { openAdd(0); });
        $('#org-parentId').on('change', syncTypeByParent);
        $('#btn-save-org').on('click', saveOrg);

        $('#org-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'child') {
                openAdd(id);
            } else if (act === 'edit') {
                openEdit(id);
            } else if (act === 'del') {
                deleteOrg(id);
            }
        });
    });
})(jQuery);
