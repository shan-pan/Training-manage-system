import request from '@/utils/request'
import studentRequest from '@/utils/studentRequest'

function client(auth) {
  return auth === 'student' ? studentRequest : request
}

function upload(file, type = 'image', auth = 'teacher') {
  const formData = new FormData()
  formData.append('file', file)
  const path = type === 'video' ? '/upload/video' : type === 'avatar' ? '/upload/avatar' : '/upload/image'
  return client(auth).post(path, formData)
}

/** POST /api/upload/image */
export function uploadImage(file, auth = 'teacher') {
  return upload(file, 'image', auth)
}

/** POST /api/upload/video */
export function uploadVideo(file, auth = 'teacher') {
  return upload(file, 'video', auth)
}

/** POST /api/upload/avatar，返回 { url } */
export function uploadAvatar(file, auth = 'teacher') {
  return upload(file, 'avatar', auth)
}

/** DELETE /api/upload/{type}/{filename} */
export function deleteUpload(type, filename, auth = 'teacher') {
  return client(auth).delete(`/upload/${type}/${filename}`)
}

/** 从 /uploads/... URL 中解析出 type 和 filename，非本地上传返回 null */
export function parseUploadUrl(url) {
  if (!url || typeof url !== 'string' || !url.startsWith('/uploads/')) return null
  const parts = url.replace('/uploads/', '').split('/')
  if (parts.length !== 2) return null
  const [dir, filename] = parts
  const type = dir === 'img' ? 'image' : dir === 'video' ? 'video' : dir === 'avatar' ? 'avatar' : null
  if (!type || !filename) return null
  return { type, filename }
}
