/* 角色管理页面脚本 */
(function ($) {
    'use strict';

    var state = {
        pageNum: 1,
        pageSize: 10,
        rows: {},
        editing: null,
        auth: { roleId: null, flat: [], childrenMap: {} }
    };

    function dataScopeText(v) {
        if (v === 1) return '全部';
        if (v === 2) return '本部门及以下';
        if (v === 3) return '本人';
        return '-';
    }

    function loadRoles(pageNum) {
        if (pageNum) {
            state.pageNum = pageNum;
        }
        AquaMES.get('/api/system/role/page', {
            pageNum: state.pageNum,
            pageSize: state.pageSize,
            roleName: $('#q-roleName').val().trim(),
            roleKey: $('#q-roleKey').val().trim(),
            status: $('#q-status').val()
        }, function (page) {
            state.rows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="8" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无角色数据</td></tr>';
            } else {
                $.each(page.list, function (i, r) {
                    state.rows[r.roleId] = r;
                    var isAdmin = r.roleKey === 'admin';
                    var statusBadge = r.status === 0
                        ? '<span class="badge text-bg-success">正常</span>'
                        : '<span class="badge text-bg-secondary">停用</span>';
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + r.roleId + '">修改</button>';
                    }
                    if (window.AQ_PERMS.auth && !isAdmin) {
                        ops += '<button class="btn btn-outline-info btn-sm me-1" data-act="auth" data-id="' + r.roleId + '">分配权限</button>';
                    }
                    if (window.AQ_PERMS.del && !isAdmin) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + r.roleId + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td>' + r.roleId + '</td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(r.roleKey) + '</span>' + (isAdmin ? ' <span class="badge text-bg-primary">内置</span>' : '') + '</td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(r.roleName) + '</td>' +
                        '<td>' + (r.roleSort === null || r.roleSort === undefined ? 0 : r.roleSort) + '</td>' +
                        '<td>' + dataScopeText(r.dataScope) + '</td>' +
                        '<td>' + statusBadge + '</td>' +
                        '<td class="text-muted">' + AquaMES.escapeHtml(r.remark || '-') + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#role-tbody').html(html);
            $('#role-total').text('共 ' + (page.total || 0) + ' 条');
            AquaMES.renderPagination($('#role-pager'), page, loadRoles);
        });
    }

    function openAdd() {
        state.editing = null;
        $('#role-form')[0].reset();
        $('#role-roleId').val('');
        $('#role-modal-title').text('新增角色');
        $('#role-roleKey').prop('disabled', false);
        $('#role-status').prop('disabled', false).val('0');
        $('#role-dataScope').prop('disabled', false).val('1');
        $('#role-roleSort').val('0');
        $('#role-hint').text('新增角色后，可在列表中点击“分配权限”为其勾选菜单与按钮。');
        AquaMES.showModal('role-modal');
    }

    function openEdit(roleId) {
        var r = state.rows[roleId];
        if (!r) return;
        state.editing = r;
        $('#role-modal-title').text('修改角色 - ' + r.roleName);
        $('#role-roleId').val(r.roleId);
        $('#role-roleKey').val(r.roleKey);
        $('#role-roleName').val(r.roleName || '');
        $('#role-roleSort').val(r.roleSort === null || r.roleSort === undefined ? 0 : r.roleSort);
        $('#role-dataScope').val(String(r.dataScope || 1));
        $('#role-status').val(String(r.status === null || r.status === undefined ? 0 : r.status));
        $('#role-remark').val(r.remark || '');
        if (r.roleKey === 'admin') {
            $('#role-roleKey').prop('disabled', true);
            $('#role-status').prop('disabled', true).val('0');
            $('#role-dataScope').prop('disabled', true).val('1');
            $('#role-hint').text('内置管理员角色默认拥有全部权限，标识、状态与数据范围固定，仅可修改名称、排序与备注。');
        } else {
            $('#role-roleKey').prop('disabled', false);
            $('#role-status').prop('disabled', false);
            $('#role-dataScope').prop('disabled', false);
            $('#role-hint').text('修改角色标识后请确认相关说明文档同步更新。');
        }
        AquaMES.showModal('role-modal');
    }

    function saveRole() {
        var isEdit = !!state.editing;
        var roleKey = $('#role-roleKey').val().trim();
        var roleName = $('#role-roleName').val().trim();
        if (!roleKey) {
            AquaMES.toast('请输入角色标识', 'warning');
            return;
        }
        if (!roleName) {
            AquaMES.toast('请输入角色名称', 'warning');
            return;
        }
        var dto = {
            roleId: isEdit ? state.editing.roleId : null,
            roleKey: roleKey,
            roleName: roleName,
            roleSort: parseInt($('#role-roleSort').val() || '0', 10),
            dataScope: parseInt($('#role-dataScope').val(), 10),
            status: parseInt($('#role-status').val(), 10),
            remark: $('#role-remark').val().trim()
        };
        var url = isEdit ? '/api/system/role/edit' : '/api/system/role/add';
        AquaMES.postJson(url, dto, function () {
            AquaMES.hideModal('role-modal');
            AquaMES.toast(isEdit ? '角色修改成功' : '角色新增成功', 'success');
            loadRoles();
        });
    }

    function deleteRole(roleId) {
        var r = state.rows[roleId];
        if (!r) return;
        AquaMES.confirmAction('确定删除角色“' + r.roleName + '（' + r.roleKey + '）”吗？删除后不可恢复。', function () {
            AquaMES.postForm('/api/system/role/delete', { roleId: roleId }, function () {
                AquaMES.toast('角色已删除', 'success');
                loadRoles();
            });
        });
    }

    /* ---------------- 角色授权 ---------------- */

    function flattenTree(nodes, depth, out) {
        $.each(nodes || [], function (i, n) {
            out.push({
                menuId: n.menuId,
                parentId: n.parentId,
                menuName: n.menuName,
                menuType: n.menuType,
                perms: n.perms,
                depth: depth
            });
            flattenTree(n.children, depth + 1, out);
        });
    }

    function cb(menuId) {
        return $('#mc-' + menuId);
    }

    function refreshIndeterminate() {
        for (var i = state.auth.flat.length - 1; i >= 0; i--) {
            var n = state.auth.flat[i];
            var kids = state.auth.childrenMap[n.menuId] || [];
            if (kids.length > 0) {
                var any = false;
                for (var j = 0; j < kids.length; j++) {
                    var $k = cb(kids[j]);
                    if ($k.prop('checked') || $k.prop('indeterminate')) {
                        any = true;
                        break;
                    }
                }
                var $node = cb(n.menuId);
                $node.prop('indeterminate', any && !$node.prop('checked'));
            }
        }
        updateAuthCount();
    }

    function updateAuthCount() {
        var count = $('.aq-menu-check:checked').length;
        $('#auth-count').text('已勾选 ' + count + ' 项');
    }

    function openAuth(roleId) {
        AquaMES.get('/api/system/role/menuTree', { roleId: roleId }, function (data) {
            var flat = [];
            flattenTree(data.tree, 0, flat);
            var childrenMap = {};
            $.each(flat, function (i, n) {
                if (!childrenMap[n.parentId]) {
                    childrenMap[n.parentId] = [];
                }
                childrenMap[n.parentId].push(n.menuId);
            });
            state.auth.roleId = data.roleId;
            state.auth.flat = flat;
            state.auth.childrenMap = childrenMap;

            var typeMap = { M: ['目录', 'text-bg-primary'], C: ['菜单', 'text-bg-info'], F: ['按钮', 'text-bg-warning'] };
            var html = '';
            $.each(flat, function (i, n) {
                var t = typeMap[n.menuType] || [n.menuType, 'text-bg-secondary'];
                html += '<div class="aq-tree-row" style="padding-left:' + (n.depth * 22) + 'px;">' +
                    '<input type="checkbox" class="form-check-input aq-menu-check" id="mc-' + n.menuId + '" value="' + n.menuId + '">' +
                    '<label class="form-check-label" for="mc-' + n.menuId + '">' +
                    '<span class="badge ' + t[1] + '">' + t[0] + '</span> ' +
                    '<span>' + AquaMES.escapeHtml(n.menuName) + '</span>' +
                    (n.perms ? ' <span class="aq-code">' + AquaMES.escapeHtml(n.perms) + '</span>' : '') +
                    '</label></div>';
            });
            $('#role-tree').html(html || '<div class="text-muted small p-2">暂无菜单数据</div>');
            $('#auth-modal-title').text('分配权限 - ' + data.roleName + '（' + data.roleKey + '）');

            var checked = data.checkedIds || [];
            $.each(checked, function (i, id) {
                cb(id).prop('checked', true);
            });
            refreshIndeterminate();
            AquaMES.showModal('auth-modal');
        });
    }

    function saveAuth() {
        if (!state.auth.roleId) return;
        var menuIds = $('.aq-menu-check:checked').map(function () { return Number($(this).val()); }).get();
        if (menuIds.length === 0) {
            AquaMES.toast('请至少勾选一个菜单或按钮权限', 'warning');
            return;
        }
        AquaMES.postJson('/api/system/role/auth', { roleId: state.auth.roleId, menuIds: menuIds }, function () {
            AquaMES.hideModal('auth-modal');
            AquaMES.toast('权限分配已保存', 'success');
            loadRoles();
        });
    }

    $(function () {
        loadRoles(1);

        $('#btn-search').on('click', function () { loadRoles(1); });
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            loadRoles(1);
        });
        $('#search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                loadRoles(1);
            }
        });
        $('#btn-add-role').on('click', openAdd);
        $('#btn-save-role').on('click', saveRole);

        $('#role-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') {
                openEdit(id);
            } else if (act === 'auth') {
                openAuth(id);
            } else if (act === 'del') {
                deleteRole(id);
            }
        });

        $('#role-tree').on('change', '.aq-menu-check', function () {
            var id = Number($(this).val());
            var checked = this.checked;
            var stack = [id];
            while (stack.length > 0) {
                var cur = stack.pop();
                var kids = state.auth.childrenMap[cur] || [];
                for (var i = 0; i < kids.length; i++) {
                    var $k = cb(kids[i]);
                    $k.prop('checked', checked).prop('indeterminate', false);
                    stack.push(kids[i]);
                }
            }
            refreshIndeterminate();
        });
        $('#btn-auth-check-all').on('click', function () {
            $('.aq-menu-check').prop('checked', true).prop('indeterminate', false);
            updateAuthCount();
        });
        $('#btn-auth-uncheck-all').on('click', function () {
            $('.aq-menu-check').prop('checked', false).prop('indeterminate', false);
            updateAuthCount();
        });
        $('#btn-save-auth').on('click', saveAuth);
    });
})(jQuery);
