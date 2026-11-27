import studentRequest from '@/utils/studentRequest'

/** GET /api/student/all-active，用于 stuId -> 学生姓名映射 */
export function getAllActiveStudents() {
  return studentRequest.get('/student/all-active')
}

/** GET /api/practice/all，用于 praId -> 实践名称映射 */
export function getAllPractices() {
  return studentRequest.get('/practice/all')
}

/** GET /api/teacher/list，用于资讯 teaId -> 教师姓名映射 */
export function getAllTeachers() {
  return studentRequest.get('/teacher/list')
}

/** GET /api/course/list（大页），用于 couId -> 课程名称映射 */
export async function getAllCourses() {
  const data = await studentRequest.get('/course/list', {
    params: { pageNum: 1, pageSize: 100, status: 1 }
  })
  return (data && data.list) || []
}
