import { request } from '@/utils/request'

export const listBudgets = (params) =>
  request({
    url: '/budgets',
    data: params,
  })

export const createBudget = (data) =>
  request({
    url: '/budgets',
    method: 'POST',
    data,
  })

export const updateBudget = (id, data) =>
  request({
    url: `/budgets/${id}`,
    method: 'PUT',
    data,
  })

export const deleteBudget = (id) =>
  request({
    url: `/budgets/${id}`,
    method: 'DELETE',
  })
