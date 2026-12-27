import { request } from '@/utils/request'

export const listBooks = () =>
  request({
    url: '/books',
  })

export const createBook = (data) =>
  request({
    url: '/books',
    method: 'POST',
    data,
  })

export const getCurrentBook = () =>
  request({
    url: '/books/current',
  })

export const setCurrentBook = (bookId) =>
  request({
    url: '/books/current',
    method: 'PUT',
    data: { bookId },
  })

export const addBookMember = (bookId, data) =>
  request({
    url: `/books/${bookId}/members`,
    method: 'POST',
    data,
  })

export const createBookInvite = (bookId) =>
  request({
    url: `/books/${bookId}/invites`,
    method: 'POST',
  })

export const acceptBookInvite = (code) =>
  request({
    url: '/books/invites/accept',
    method: 'POST',
    data: { code },
  })
