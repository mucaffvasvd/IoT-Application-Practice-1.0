/* 数据字典页面脚本 */
(function ($) {
    'use strict';

    var state = {
        typePageNum: 1,
        typePageSize: 10,
        dataPageNum: 1,
        dataPageSize: 10,
        typeRows: {},
        dataRows: {},
        selectedType: null,
        selectedTypeName: '',
        editingType: null,
        editingData: null
    };

    /* ---------------- 字典类型 ---------------- */

    function loadTypes(pageNum) {
        if (pageNum) {
            state.typePageNum = pageNum;
        }
        AquaMES.get('/api/system/dict/type/page', {
            pageNum: state.typePageNum,
            pageSize: state.typePageSize,
            dictName: $('#q-dictName').val().trim(),
            dictType: $('#q-dictType').val().trim()
        }, function (page) {
            state.typeRows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="4" class="aq-empty"><i class="bi bi-inbox me-1"></i>暂无字典类型</td></tr>';
            } else {
                $.each(page.list, function (i, t) {
                    state.typeRows[t.dictType] = t;
                    html += '<tr class="aq-dict-type-row" data-type="' + AquaMES.escapeHtml(t.dictType) + '">' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(t.dictName) + '</td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(t.dictType) + '</span></td>' +
                        '<td>' + (t.status === 0 ? '<span class="badge text-bg-success">正常</span>' : '<span class="badge text-bg-secondary">停用</span>') + '</td>' +
                        '<td class="text-end aq-actions">' +
                        (window.AQ_PERMS.edit ? '<button class="btn btn-outline-primary btn-sm me-1" data-act="editType" data-id="' + t.dictType + '">修改</button>' : '') +
                        (window.AQ_PERMS.del ? '<button class="btn btn-outline-danger btn-sm" data-act="delType" data-id="' + t.dictType + '">删除</button>' : '') +
                        '</td></tr>';
                });
            }
            $('#type-tbody').html(html);
            $('#type-total').text('共 ' + (page.total || 0) + ' 个字典类型');
            AquaMES.renderPagination($('#type-pager'), page, loadTypes);

            if (state.selectedType && state.typeRows[state.selectedType]) {
                selectType(state.selectedType);
            } else if (page.list && page.list.length > 0) {
                selectType(page.list[0].dictType);
            } else {
                clearDataPanel();
            }
        });
    }

    function highlightType() {
        $('#type-tbody tr').removeClass('selected');
        if (state.selectedType) {
            $('#type-tbody tr[data-type="' + state.selectedType + '"]').addClass('selected');
        }
    }

    function selectType(dictType) {
        var t = state.typeRows[dictType];
        if (!t) return;
        var changed = state.selectedType !== dictType;
        state.selectedType = dictType;
        state.selectedTypeName = t.dictName;
        highlightType();
        $('#data-title').html('<i class="bi bi-list-ul me-1 text-primary"></i>字典数据：' + AquaMES.escapeHtml(t.dictName) + ' <span class="aq-code ms-1">' + AquaMES.escapeHtml(dictType) + '</span>');
        $('#q-dataLabel, #q-dataStatus, #btn-data-search, #btn-data-reset').prop('disabled', false);
        $('#btn-add-data').prop('disabled', false);
        if (changed) {
            $('#data-search-form')[0].reset();
        }
        loadData(1);
    }

    function clearDataPanel() {
        state.selectedType = null;
        state.selectedTypeName = '';
        state.dataRows = {};
        $('#data-title').html('<i class="bi bi-list-ul me-1 text-primary"></i>字典数据（请选择左侧字典类型）');
        $('#q-dataLabel, #q-dataStatus, #btn-data-search, #btn-data-reset').prop('disabled', true);
        $('#btn-add-data').prop('disabled', true);
        $('#data-tbody').html('<tr><td colspan="8" class="aq-empty">请先选择左侧字典类型</td></tr>');
        $('#data-total').text('');
        $('#data-pager').empty();
    }

    function openTypeAdd() {
        state.editingType = null;
        $('#type-form')[0].reset();
        $('#type-dictId').val('');
        $('#type-modal-title').text('新增字典类型');
        $('#type-dictType').prop('disabled', false);
        $('#type-status').val('0');
        $('#type-dictType-hint').text('编码用于接口与页面取值，创建后不可修改。');
        AquaMES.showModal('type-modal');
    }

    function openTypeEdit(dictType) {
        var t = state.typeRows[dictType];
        if (!t) return;
        state.editingType = t;
        $('#type-modal-title').text('修改字典类型 - ' + t.dictName);
        $('#type-dictId').val(t.dictId);
        $('#type-dictName').val(t.dictName || '');
        $('#type-dictType').val(t.dictType || '').prop('disabled', true);
        $('#type-status').val(String(t.status === null || t.status === undefined ? 0 : t.status));
        $('#type-remark').val(t.remark || '');
        $('#type-dictType-hint').text('字典类型编码创建后不可修改。');
        AquaMES.showModal('type-modal');
    }

    function saveType() {
        var isEdit = !!state.editingType;
        var dictName = $('#type-dictName').val().trim();
        var dictType = $('#type-dictType').val().trim();
        if (!dictName) {
            AquaMES.toast('请输入字典名称', 'warning');
            return;
        }
        if (!dictType) {
            AquaMES.toast('请输入字典类型编码', 'warning');
            return;
        }
        var dto = {
            dictId: isEdit ? state.editingType.dictId : null,
            dictName: dictName,
            dictType: dictType,
            status: parseInt($('#type-status').val(), 10),
            remark: $('#type-remark').val().trim()
        };
        var url = isEdit ? '/api/system/dict/type/edit' : '/api/system/dict/type/add';
        AquaMES.postJson(url, dto, function () {
            AquaMES.hideModal('type-modal');
            AquaMES.toast(isEdit ? '字典类型修改成功' : '字典类型新增成功', 'success');
            if (!isEdit) {
                // 新增后清空筛选并尽量定位到新类型
                state.selectedType = dictType;
            }
            loadTypes(isEdit ? undefined : 1);
        });
    }

    function deleteType(dictType) {
        var t = state.typeRows[dictType];
        if (!t) return;
        AquaMES.confirmAction('确定删除字典类型“' + t.dictName + '（' + t.dictType + '）”吗？存在字典数据时需先删除其字典项。', function () {
            AquaMES.postForm('/api/system/dict/type/delete', { dictId: t.dictId }, function () {
                AquaMES.toast('字典类型已删除', 'success');
                if (state.selectedType === dictType) {
                    state.selectedType = null;
                }
                loadTypes();
            });
        });
    }

    /* ---------------- 字典数据 ---------------- */

    function loadData(pageNum) {
        if (!state.selectedType) return;
        if (pageNum) {
            state.dataPageNum = pageNum;
        }
        AquaMES.get('/api/system/dict/data/page', {
            pageNum: state.dataPageNum,
            pageSize: state.dataPageSize,
            dictType: state.selectedType,
            dictLabel: $('#q-dataLabel').val().trim(),
            status: $('#q-dataStatus').val()
        }, function (page) {
            state.dataRows = {};
            var html = '';
            if (!page.list || page.list.length === 0) {
                html = '<tr><td colspan="8" class="aq-empty"><i class="bi bi-inbox me-1"></i>该字典类型下暂无字典数据</td></tr>';
            } else {
                $.each(page.list, function (i, d) {
                    state.dataRows[d.dictCode] = d;
                    var cssClass = d.cssClass || 'text-bg-secondary';
                    var ops = '';
                    if (window.AQ_PERMS.edit) {
                        ops += '<button class="btn btn-outline-primary btn-sm me-1" data-act="editData" data-id="' + d.dictCode + '">修改</button>';
                    }
                    if (window.AQ_PERMS.del) {
                        ops += '<button class="btn btn-outline-danger btn-sm" data-act="delData" data-id="' + d.dictCode + '">删除</button>';
                    }
                    html += '<tr>' +
                        '<td class="text-muted">' + d.dictCode + '</td>' +
                        '<td>' + (d.dictSort === null || d.dictSort === undefined ? 0 : d.dictSort) + '</td>' +
                        '<td class="fw-semibold">' + AquaMES.escapeHtml(d.dictLabel) + '</td>' +
                        '<td><span class="aq-code">' + AquaMES.escapeHtml(d.dictValue) + '</span></td>' +
                        '<td><span class="badge ' + AquaMES.escapeHtml(cssClass) + '">' + AquaMES.escapeHtml(d.dictLabel) + '</span></td>' +
                        '<td>' + (d.isDefault === '1' ? '<span class="badge text-bg-success">是</span>' : '<span class="text-muted">否</span>') + '</td>' +
                        '<td>' + (d.status === 0 ? '<span class="badge text-bg-success">正常</span>' : '<span class="badge text-bg-secondary">停用</span>') + '</td>' +
                        '<td class="text-end aq-actions">' + (ops || '<span class="text-muted small">-</span>') + '</td>' +
                        '</tr>';
                });
            }
            $('#data-tbody').html(html);
            $('#data-total').text('共 ' + (page.total || 0) + ' 条字典数据');
            AquaMES.renderPagination($('#data-pager'), page, loadData);
        });
    }

    function updateStylePreview() {
        var cls = $('#data-cssClass').val().trim() || 'text-bg-secondary';
        var label = $('#data-dictLabel').val().trim() || '示例';
        $('#data-style-preview').attr('class', 'badge ' + cls).text(label);
    }

    function openDataAdd() {
        if (!state.selectedType) {
            AquaMES.toast('请先选择左侧字典类型', 'warning');
            return;
        }
        state.editingData = null;
        $('#data-form')[0].reset();
        $('#data-dictCode').val('');
        $('#data-dictTypeHidden').val(state.selectedType);
        $('#data-modal-title').text('新增字典项 - ' + state.selectedTypeName);
        $('#data-dictSort').val('0');
        $('#data-isDefault').val('0');
        $('#data-status').val('0');
        updateStylePreview();
        AquaMES.showModal('data-modal');
    }

    function openDataEdit(dictCode) {
        var d = state.dataRows[dictCode];
        if (!d) return;
        state.editingData = d;
        $('#data-modal-title').text('修改字典项 - ' + d.dictLabel);
        $('#data-dictCode').val(d.dictCode);
        $('#data-dictTypeHidden').val(d.dictType);
        $('#data-dictLabel').val(d.dictLabel || '');
        $('#data-dictValue').val(d.dictValue || '');
        $('#data-dictSort').val(d.dictSort === null || d.dictSort === undefined ? 0 : d.dictSort);
        $('#data-cssClass').val(d.cssClass || '');
        $('#data-isDefault').val(d.isDefault || '0');
        $('#data-status').val(String(d.status === null || d.status === undefined ? 0 : d.status));
        $('#data-remark').val(d.remark || '');
        updateStylePreview();
        AquaMES.showModal('data-modal');
    }

    function saveData() {
        var isEdit = !!state.editingData;
        var dictType = isEdit ? state.editingData.dictType : state.selectedType;
        var dictLabel = $('#data-dictLabel').val().trim();
        var dictValue = $('#data-dictValue').val().trim();
        if (!dictLabel) {
            AquaMES.toast('请输入字典标签', 'warning');
            return;
        }
        if (!dictValue) {
            AquaMES.toast('请输入字典键值', 'warning');
            return;
        }
        var dto = {
            dictCode: isEdit ? state.editingData.dictCode : null,
            dictType: dictType,
            dictLabel: dictLabel,
            dictValue: dictValue,
            dictSort: parseInt($('#data-dictSort').val() || '0', 10),
            cssClass: $('#data-cssClass').val().trim(),
            isDefault: $('#data-isDefault').val(),
            status: parseInt($('#data-status').val(), 10),
            remark: $('#data-remark').val().trim()
        };
        var url = isEdit ? '/api/system/dict/data/edit' : '/api/system/dict/data/add';
        AquaMES.postJson(url, dto, function () {
            AquaMES.hideModal('data-modal');
            AquaMES.toast(isEdit ? '字典项修改成功' : '字典项新增成功', 'success');
            loadData();
        });
    }

    function deleteData(dictCode) {
        var d = state.dataRows[dictCode];
        if (!d) return;
        AquaMES.confirmAction('确定删除字典项“' + d.dictLabel + '（' + d.dictValue + '）”吗？', function () {
            AquaMES.postForm('/api/system/dict/data/delete', { dictCode: dictCode }, function () {
                AquaMES.toast('字典项已删除', 'success');
                loadData();
            });
        });
    }

    $(function () {
        loadTypes(1);

        $('#btn-type-search').on('click', function () { loadTypes(1); });
        $('#btn-type-reset').on('click', function () {
            $('#type-search-form')[0].reset();
            loadTypes(1);
        });
        $('#type-search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                loadTypes(1);
            }
        });
        $('#btn-add-type').on('click', openTypeAdd);
        $('#btn-save-type').on('click', saveType);
        $('#type-tbody').on('click', 'tr.aq-dict-type-row', function (e) {
            if ($(e.target).closest('button').length > 0) return;
            selectType($(this).attr('data-type'));
        });
        $('#type-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = $(this).data('id');
            if (act === 'editType') {
                openTypeEdit(id);
            } else if (act === 'delType') {
                deleteType(id);
            }
        });

        $('#btn-data-search').on('click', function () { loadData(1); });
        $('#btn-data-reset').on('click', function () {
            $('#data-search-form')[0].reset();
            loadData(1);
        });
        $('#data-search-form').on('keydown', 'input', function (e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                loadData(1);
            }
        });
        $('#btn-add-data').on('click', openDataAdd);
        $('#btn-save-data').on('click', saveData);
        $('#data-tbody').on('click', 'button[data-act]', function () {
            var act = $(this).data('act');
            var id = Number($(this).data('id'));
            if (act === 'editData') {
                openDataEdit(id);
            } else if (act === 'delData') {
                deleteData(id);
            }
        });
        $('#data-cssClass, #data-dictLabel').on('input', updateStylePreview);
    });
})(jQuery);
