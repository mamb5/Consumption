import { request } from '@/utils/request'

export const createLedgerEntry = (data) =>
  request({
    url: '/ledger/entries',
    method: 'POST',
    data,
  })

export const updateLedgerEntry = (id, data) =>
  request({
    url: `/ledger/entries/${id}`,
    method: 'PUT',
    data,
  })

export const deleteLedgerEntry = (id) =>
  request({
    url: `/ledger/entries/${id}`,
    method: 'DELETE',
  })

export const getLedgerEntry = (id) =>
  request({
    url: `/ledger/entries/${id}`,
  })

export const listLedgerEntries = (params) =>
  request({
    url: '/ledger/entries',
    data: params,
  })

export const getLedgerSummary = (params) =>
  request({
    url: '/ledger/summary',
    data: params,
  })

export const listCategories = (params) =>
  request({
    url: '/ledger/categories',
    data: params,
  })

export const createCategory = (data) =>
  request({
    url: '/ledger/categories',
    method: 'POST',
    data,
  })

export const updateCategory = (id, data) =>
  request({
    url: `/ledger/categories/${id}`,
    method: 'PUT',
    data,
  })

export const deleteCategory = (id) =>
  request({
    url: `/ledger/categories/${id}`,
    method: 'DELETE',
  })

export const listPaymentMethods = () =>
  request({
    url: '/ledger/payment-methods',
  })

export const createPaymentMethod = (data) =>
  request({
    url: '/ledger/payment-methods',
    method: 'POST',
    data,
  })

export const updatePaymentMethod = (id, data) =>
  request({
    url: `/ledger/payment-methods/${id}`,
    method: 'PUT',
    data,
  })

export const deletePaymentMethod = (id) =>
  request({
    url: `/ledger/payment-methods/${id}`,
    method: 'DELETE',
  })

export const listTags = () =>
  request({
    url: '/ledger/tags',
  })

export const createTag = (data) =>
  request({
    url: '/ledger/tags',
    method: 'POST',
    data,
  })

export const exportLedgerCsv = (params) =>
  request({
    url: '/ledger/export',
    data: params,
    responseType: 'arraybuffer',
    raw: true,
  })
