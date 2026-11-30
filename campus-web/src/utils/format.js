export const ORDER_STATUS = {
  WAIT_DISPATCH: { label: '待派单', type: 'warning' },
  WAIT_ACCEPT: { label: '待接单', type: 'warning' },
  REPAIRING: { label: '维修中', type: 'primary' },
  WAIT_EVALUATE: { label: '待评价', type: 'success' },
  FINISHED: { label: '已闭环', type: 'info' },
  CANCELED: { label: '已撤销', type: 'danger' }
}

export const LEVEL = {
  HIGH: { label: '紧急', type: 'danger' },
  MID: { label: '一般', type: 'warning' },
  LOW: { label: '低', type: 'info' }
}

export function statusLabel(s) {
  return (ORDER_STATUS[s] || {}).label || s
}

export function statusType(s) {
  return (ORDER_STATUS[s] || {}).type || 'info'
}

export function levelLabel(l) {
  return (LEVEL[l] || {}).label || l
}

export function levelType(l) {
  return (LEVEL[l] || {}).type || 'info'
}

export function fmtTime(t) {
  if (!t) return '-'
  return String(t).replace('T', ' ').substring(0, 16)
}
