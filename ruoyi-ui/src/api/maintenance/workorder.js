import request, { download } from '@/utils/request'

export function listWorkOrder(query) {
  return request({
    url: '/maintenance/workorder/list',
    method: 'get',
    params: query
  })
}

export function getWorkOrderStats() {
  return request({
    url: '/maintenance/workorder/stats',
    method: 'get'
  })
}

export function getWorkOrder(id) {
  return request({
    url: '/maintenance/workorder/' + id,
    method: 'get'
  })
}

export function saveWorkOrderDraft(data) {
  return request({
    url: '/maintenance/workorder/draft',
    method: 'post',
    data
  })
}

export function submitWorkOrderReport(data) {
  return request({
    url: '/maintenance/workorder/report',
    method: 'post',
    data
  })
}

export function updateWorkOrder(data) {
  return request({
    url: '/maintenance/workorder',
    method: 'put',
    data
  })
}

export function assignWorkOrder(data) {
  return request({
    url: '/maintenance/workorder/assign',
    method: 'post',
    data
  })
}

export function reassignWorkOrder(data) {
  return request({
    url: '/maintenance/workorder/reassign',
    method: 'put',
    data
  })
}

export function acceptWorkOrder(data) {
  return request({
    url: '/maintenance/workorder/accept',
    method: 'post',
    data
  })
}

export function closeWorkOrder(id) {
  return request({
    url: '/maintenance/workorder/close/' + id,
    method: 'post'
  })
}

export function batchAssignWorkOrder(data) {
  return request({
    url: '/maintenance/workorder/batch/assign',
    method: 'post',
    data
  })
}

export function batchCloseWorkOrder(data) {
  return request({
    url: '/maintenance/workorder/batch/close',
    method: 'post',
    data
  })
}

export function exportWorkOrder(query) {
  return download('/maintenance/workorder/export', query, `workorder_${Date.now()}.xlsx`)
}
