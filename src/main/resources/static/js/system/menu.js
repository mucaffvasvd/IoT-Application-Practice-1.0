/* 菜单管理页面脚本 */
(function ($) {
    'use strict';

    var state = { flat: [], map: {}, editing: null };

    var typeMap = {
        M: { text: '目录', cls: 'text-bg-primary' },
        C: { text: '菜单', cls: 'text-bg-info' },
        F: { text: '按钮', cls: 'text-bg-warning' }
    };

    function flattenTree(nodes, depth, out) {
        $.each(nodes || [], function (i, n) {
            var copy = $.extend({}, n, { depth: depth });
            delete copy.children;
            out.push(copy);
            flattenTree(n.children, depth + 1, out);
        });
    }

    function loadMenus() {
        AquaMES.get('/api/system/menu/tree', {}, function (tree) {
            state.flat = [];
            flattenTree(tree, 0, state.flat);
            state.map = {};
            $.each(state.flat, function (i, n) {
                state.map[n.menuId] = n;
            });
            render();
        });
    }

    function matches(n, keyword, type, status) {
        if (type && n.menuType !== type) return false;
        if (status !== '' && String(n.status) !== String(status)) return false;
        if (keyword) {
            var kw = keyword.toLowerCase();
            var text = [n.menuName, n.perms, n.path, n.component].join(' ').toLowerCase();
            if (text.indexOf(kw) < 0) return false;
        }
        return true;
    }

    function render() {
        var keyword = $('#q-keyword').val().trim();
        var type = $('#q-menuType').val();
        var status = $('#q-status').val();
        var filtered = !!(keyword || type || status !== '');
        var visible = {};
        if (filtered) {
            $.each(state.flat, function (i, n) {
                if (matches(n, keyword, type, status)) {
                    var cur = n;
                    var guard = 0;
                    while (cur && guard++ < 20) {
                        visible[cur.menuId] = true;
                        cur = state.map[cur.parentId];
                    }
                }
            });
        }
        var html = '';
        var shown = 0;
        $.each(state.flat, function (i, n) {
            if (filtered && !visible[n.menuId]) return;
            shown++;
            var t = typeMap[n.menuType] || { text: n.menuType, cls: 'text-bg-secondary' };
            var iconHtml = n.icon ? '<i class="bi ' + AquaMES.escapeHtml(n.icon) + ' me-1 text-primary"></i>' : '';
            var indent = new Array(n.depth + 1).join('&nbsp;&nbsp;&nbsp;&nbsp;');
            var branch = n.depth > 0 ? '<span class="text-muted me-1">└</span>' : '';
            var ops = '';
            if (window.AQ_PERMS.add && n.menuType !== 'F') {
                var childLabel = n.menuType === 'M' ? '新增菜单' : '新增按钮';
                ops += '<button class="btn btn-outline-success btn-sm me-1" data-act="addChild" data-id="' + n.menuId + '">' + childLabel + '</button>';
            }
            if (window.AQ_PERMS.edit) {
                ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="edit" data-id="' + n.menuId + '">修改</button>';
            }
            if (window.AQ_PERMS.del) {
                ops += '<button class="btn btn-outline-danger btn-sm" data-act="del" data-id="' + n.menuId + '">删除</button>';
            }
            html += '<tr>' +
                '<td>' + indent + branch + iconHtml + '<span class="' + (n.menuType === 'F' ? 'text-muted' : 'fw-semibold') + '">' + AquaMES.escapeHtml(n.menuName) + '</span>' + '</td>' +
                '<td><span class="badge ' + t.cls + '">' + t.text + '</span></td>' +
                '<td>' + (n.orderNum === null || n.orderNum === undefined ? 0 : n.orderNum) + '</td>' +
                '<td>' + (n.path ? '<span class="aq-code">' + AquaMES.escapeHtml(n.path) + '</span>' : '-') + '</td>' +
                '<td>' + (n.component ? '<span class="text-muted small">' + AquaMES.escapeHtml(n.component) + '</span>' : '-') + '</td>' +
                '<td>' + (n.perms ? '<span class="aq-code">' + AquaMES.escapeHtml(n.perms) + '</span>' : '-') + '</td>' +
                '<td>' + (n.visible === '0' ? '<span class="badge text-bg-light text-dark border">显示</span>' : '<span class="badge text-bg-secondary">隐藏</span>') + '</td>' +
                '<td>' + (n.status === '0' ? '<span class="badge text-bg-success">正常</span>' : '<span class="badge text-bg-danger">停用</span>') + '</td>' +
                '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                '</tr>';
        });
        if (shown === 0) {
            html = '<tr><td colspan="9" class="aq-empty"><i class="bi bi-inbox me-1"></i>没有符合条件的菜单</td></tr>';
        }
        $('#menu-tbody').html(html);
        $('#menu-total').text((filtered ? '筛选出 ' + shown + ' 条 / ' : '共 ') + state.flat.length + ' 条菜单权限');
    }

    function descendantSet(menuId) {
        var excluded = {};
        excluded[menuId] = true;
        $.each(state.flat, function (i, n) {
            var cur = n;
            var guard = 0;
            while (cur && cur.parentId && guard++ < 20) {
                if (cur.parentId === menuId) {
                    excluded[n.menuId] = true;
                    break;
                }
                cur = state.map[cur.parentId];
            }
        });
        return excluded;
    }

    function buildParentOptions(type, currentId, selectedParentId) {
        var $sel = $('#menu-parentId');
        $sel.empty();
        if (type === 'M') {
            $sel.append('<option value="0">根目录</option>');
            $sel.val('0').prop('disabled', true);
            return;
        }
        $sel.prop('disabled', false);
        var targetType = type === 'C' ? 'M' : 'C';
        $sel.append('<option value="">' + (type === 'C' ? '请选择上级目录' : '请选择上级菜单') + '</option>');
        var excluded = currentId ? descendantSet(currentId) : {};
        $.each(state.flat, function (i, n) {
            if (n.menuType === targetType && !excluded[n.menuId]) {
                var indent = new Array(n.depth + 1).join('　');
                $sel.append('<option value="' + n.menuId + '">' + indent + (n.depth > 0 ? '└ ' : '') + AquaMES.escapeHtml(n.menuName) + '（' + n.menuId + '）</option>');
            }
        });
        if (selectedParentId) {
            $sel.val(String(selectedParentId));
        }
    }

    function toggleFields() {
        var type = $('#menu-menuType').val();
        $('#menu-path-group').toggleClass('d-none', type === 'F');
        $('#menu-component-group').toggleClass('d-none', type !== 'C');
        $('#menu-perms-group').toggleClass('d-none', type === 'M');
        $('#menu-icon-group').toggleClass('d-none', type === 'F');
        $('#menu-path-label').toggleClass('aq-required', type === 'M' || type === 'C');
        $('#menu-component-group label').toggleClass('aq-required', type === 'C');
        $('#menu-perms-group label').toggleClass('aq-required', type === 'C' || type === 'F');
        if (type === 'M') {
            $('#menu-hint').text('目录为顶级节点（上级固定为根目录），必须填写路由地址，如 /system。');
        } else if (type === 'C') {
            $('#menu-hint').text('菜单挂在目录下，路由地址、组件路径、权限标识均必填；左侧菜单将按 role_menu 授权显示。');
        } else {
            $('#menu-hint').text('按钮挂在菜单下，仅需权限标识（如 system:user:add），用于接口与页面按钮鉴权。');
        }
    }

    function openAdd(parentId, type) {
        state.editing = null;
        var parent = parentId ? state.map[parentId] : null;
        var menuType = type || (parent ? (parent.menuType === 'M' ? 'C' : 'F') : 'C');
        $('#menu-form')[0].reset();
        $('#menu-menuId').val('');
        $('#menu-modal-title').text(parent ? ('新增下级 - ' + parent.menuName) : '新增菜单');
        $('#menu-menuType').val(menuType);
        buildParentOptions(menuType, null, parentId || '');
        $('#menu-orderNum').val('0');
        $('#menu-visible').val('0');
        $('#menu-status').val('0');
        toggleFields();
        AquaMES.showModal('menu-modal');
    }

    function openEdit(menuId) {
        var n = state.map[menuId];
        if (!n) return;
        state.editing = n;
        $('#menu-modal-title').text('修改菜单 - ' + n.menuName);
        $('#menu-menuId').val(n.menuId);
        $('#menu-menuType').val(n.menuType);
        buildParentOptions(n.menuType, n.menuId, n.parentId);
        $('#menu-menuName').val(n.menuName || '');
        $('#menu-orderNum').val(n.orderNum === null || n.orderNum === undefined ? 0 : n.orderNum);
        $('#menu-path').val(n.path || '');
        $('#menu-component').val(n.component || '');
        $('#menu-perms').val(n.perms || '');
        $('#menu-icon').val(n.icon || '');
        $('#menu-visible').val(n.visible || '0');
        $('#menu-status').val(n.status || '0');
        toggleFields();
        AquaMES.showModal('menu-modal');
    }

    function saveMenu() {
        var isEdit = !!state.editing;
        var type = $('#menu-menuType').val();
        var name = $('#menu-menuName').val().trim();
        var parentId = type === 'M' ? 0 : parseInt($('#menu-parentId').val() || '0', 10);
        if (!name) {
            AquaMES.toast('请输入菜单名称', 'warning');
            return;
        }
        if (type !== 'M' && !parentId) {
            AquaMES.toast(type === 'C' ? '请选择上级目录' : '请选择上级菜单', 'warning');
            return;
        }
        var dto = {
            menuId: isEdit ? state.editing.menuId : null,
            menuName: name,
            parentId: parentId,
            orderNum: parseInt($('#menu-orderNum').val() || '0', 10),
            menuType: type,
            path: $('#menu-path').val().trim(),
            component: $('#menu-component').val().trim(),
            perms: $('#menu-perms').val().trim(),
            icon: $('#menu-icon').val().trim(),
            visible: $('#menu-visible').val(),
            status: $('#menu-status').val()
        };
        var url = isEdit ? '/api/system/menu/edit' : '/api/system/menu/add';
        AquaMES.postJson(url, dto, function () {
            AquaMES.hideModal('menu-modal');
            AquaMES.toast(isEdit ? '菜单修改成功' : '菜单新增成功', 'success');
            loadMenus();
        });
    }

    function deleteMenu(menuId) {
        var n = state.map[menuId];
        if (!n) return;
        AquaMES.confirmAction('确定删除' + (typeMap[n.menuType] ? typeMap[n.menuType].text : '菜单') + '“' + n.menuName + '”吗？若存在下级菜单将无法删除。', function () {
            AquaMES.postForm('/api/system/menu/delete', { menuId: menuId }, function () {
                AquaMES.toast('菜单已删除', 'success');
                loadMenus();
            });
        });
    }

    $(function () {
        loadMenus();

        $('#btn-search').on('click', render);
        $('#btn-reset').on('click', function () {
            $('#search-form')[0].reset();
            render();
        });
        $('#q-keyword').on('keydown', function (e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                render();
            }
        });
        $('#q-menuType, #q-status').on('change', render);
        $('#btn-add-menu').on('click', function () { openAdd(null, 'C'); });
        $('#btn-save-menu').on('click', saveMenu);

        $('#menu-menuType').on('change', function () {
            var type = $(this).val();
            buildParentOptions(type, state.editing ? state.editing.menuId : null, '');
            toggleFields();
        });

        $('#menu-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'edit') {
                openEdit(id);
            } else if (act === 'del') {
                deleteMenu(id);
            } else if (act === 'addChild') {
                var parent = state.map[id];
                if (parent) {
                    openAdd(id, parent.menuType === 'M' ? 'C' : 'F');
                }
            }
        });
    });
})(jQuery);
